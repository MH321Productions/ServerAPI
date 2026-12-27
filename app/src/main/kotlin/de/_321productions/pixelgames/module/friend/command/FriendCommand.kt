package de._321productions.pixelgames.module.friend.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import com.mojang.brigadier.tree.LiteralCommandNode
import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.command.CmdErrors
import de._321productions.pixelgames.command.CmdErrors.simpleComponentException
import de._321productions.pixelgames.command.CommandProvider
import de._321productions.pixelgames.command.resolvePlayerArgument
import de._321productions.pixelgames.module.friend.FriendModule
import de._321productions.pixelgames.module.friend.FriendModuleImpl
import de._321productions.pixelgames.module.friend.event.FriendRequestJumpEvent
import de._321productions.pixelgames.util.collection.paginate
import de._321productions.pixelgames.util.formatting.StringFormatter
import de._321productions.pixelgames.util.functional.KotlinBukkitRunnable
import de._321productions.pixelgames.util.functional.coroutineFuture
import de._321productions.pixelgames.util.functional.runServerTaskWhenComplete
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands.argument
import io.papermc.paper.command.brigadier.Commands.literal
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import net.kyori.adventure.text.Component.newline
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.event.ClickEvent.runCommand
import net.kyori.adventure.text.event.HoverEvent.showText
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import net.luckperms.api.model.user.User
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.util.*
import java.util.concurrent.CompletableFuture

class FriendCommand(private val main: Main, private val api: ApiImpl, private val module: FriendModuleImpl) : CommandProvider {

    private val msg = Msg(main)

    override val command: LiteralCommandNode<CommandSourceStack> = literal("friend")
        .requires { it.sender is Player && it.sender.hasPermission("api.friend.use") }
        .then(literal("add")
            .then(argument("player", ArgumentTypes.player())
                .executes { addFriend(it, it.resolvePlayerArgument("player")) }
            )
        )
        .then(literal("accept")
            .then(argument("player", StringArgumentType.string())
                .executes { acceptFriend(it, StringArgumentType.getString(it, "player")) }
                .suggests(::suggestIncomingRequests)
            )
        )
        .then(literal("deny")
            .then(argument("player", StringArgumentType.string())
                .executes { denyFriend(it, StringArgumentType.getString(it, "player")) }
                .suggests(::suggestIncomingRequests)
            )
        )
        .then(literal("remove")
            .then(argument("player", StringArgumentType.string())
                .executes { removeFriend(it, StringArgumentType.getString(it, "player")) }
                .suggests(::suggestFriends)
            )
        )
        .then(literal("list")
            .then(literal("friends")
                .then(argument("page", IntegerArgumentType.integer(1))
                    .executes { listFriends(it, IntegerArgumentType.getInteger(it, "page")) }
                )
                .executes { listFriends(it) } // friend list friends -> friend list friends 1
            )
            .then(literal("requests")
                .executes { listRequests(it) }
            )
            .then(argument("page", IntegerArgumentType.integer(1)) // friend list <page> -> friend list friends <page>
                .executes { listFriends(it, IntegerArgumentType.getInteger(it, "page")) }
            )
            .executes { listFriends(it) } // friend list -> friend list friends 1
        )
        .then(literal("jump")
            .then(argument("player", StringArgumentType.string())
                .executes { jumpToFriend(it, StringArgumentType.getString(it, "player")) }
                .suggests(::suggestOnlineFriends)
            )
        )
        .build()

    override val description = "Verwaltet Freunde"

    //region Invite/Accept/Deny/Remove
    private fun addFriend(context: CommandContext<CommandSourceStack>, other: Player): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        if (other.uniqueId == player.uniqueId) throw msg.noRequestToSelf.create()

        if (module.addRequest(player.uniqueId, other.uniqueId)) {
            player.sendMessage(msg.requestSent(other))
            other.sendMessage(text()
                .append(FriendModule.msgPrefix)
                .append(text("Der Spieler ", NamedTextColor.GRAY))
                .append(StringFormatter.formatPlayerName(player, main.perms.getHighestRank(player)))
                .append(text(" möchte mit dir befreundet sein.", NamedTextColor.GRAY))
                .append(newline())
                .append(FriendModule.msgPrefix)
                .append(text("Annehmen", NamedTextColor.GREEN, TextDecoration.BOLD)
                    .clickEvent(runCommand("/friend accept ${player.name}"))
                )
                .append(text(" | ", NamedTextColor.DARK_GRAY))
                .append(text("Löschen", NamedTextColor.RED, TextDecoration.BOLD)
                    .clickEvent(runCommand("/friend deny ${player.name}"))
                )
                .build()
            )
        } else {
            if (module.hasOutgoingRequest(player.uniqueId, other.uniqueId)) throw msg.requestSentAlready.create()
            if (module.hasFriend(player.uniqueId, other.uniqueId)) throw msg.alreadyFriend.create()
            if (module.blocksRequests(other.uniqueId)) throw msg.noRequestAllowed.create()

            if (module.hasIncomingRequest(player.uniqueId, other.uniqueId)) {
                //Other player already sent request, add friend
                module.removeRequest(player.uniqueId, other.uniqueId)
                if (module.addFriend(player, other)) {
                    player.sendMessage(msg.friendAdded(other))
                    other.sendMessage(msg.friendAdded(player))
                }
            }
        }

        return Command.SINGLE_SUCCESS
    }

    private fun acceptFriend(context: CommandContext<CommandSourceStack>, name: String): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val query = queryPlayer(name)
        val other = main.server.getOfflinePlayer(query.uuid)

        if (!module.hasIncomingRequest(player.uniqueId, query.uuid)) throw msg.noIncomingRequest.create()

        module.removeRequest(player.uniqueId, query.uuid)

        coroutineFuture {
            if (module.addFriendAsync(player, query.uuid)) {
                player.sendMessage(msg.friendAddedAsync(query.uuid)) //TODO: Maybe send message over server task
                if (query.isOnline) other.player!!.sendMessage(msg.friendAdded(player))
            }
        }

        return Command.SINGLE_SUCCESS
    }

    private fun denyFriend(context: CommandContext<CommandSourceStack>, name: String): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val query = queryPlayer(name)
        val other = main.server.getOfflinePlayer(query.uuid)

        if (!module.hasIncomingRequest(player.uniqueId, query.uuid)) throw msg.noIncomingRequest.create()

        module.removeRequest(player.uniqueId, query.uuid)

        coroutineFuture {
            player.sendMessage(msg.incomingRequestDeniedAsync(query.uuid)) //TODO: Maybe send message over server task
            if (query.isOnline) other.player!!.sendMessage(msg.outgoingRequestDenied(player))
        }

        return Command.SINGLE_SUCCESS
    }

    private fun removeFriend(context: CommandContext<CommandSourceStack>, name: String): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val query = queryPlayer(name)
        val other = main.server.getOfflinePlayer(query.uuid)

        if (!module.hasFriend(player.uniqueId, query.uuid)) throw msg.noFriend.create()

        module.removeFriend(player.uniqueId, query.uuid)

        coroutineFuture {
            player.sendMessage(msg.friendRemovedAsync(query.uuid)) //TODO: Maybe send message over server task
            if (query.isOnline) other.player!!.sendMessage(msg.friendRemoved(player))
        }

        return Command.SINGLE_SUCCESS
    }

    private fun suggestIncomingRequests(context: CommandContext<CommandSourceStack>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> = coroutineFuture {
        if (context.source.sender is Player) {
            val player = context.source.sender as Player
            module.getIncomingRequests(player.uniqueId)
                .map { main.perms.getOfflineUserAsync(it).username ?: it.toString() }
                .filter { it.lowercase().startsWith(builder.remainingLowerCase) }
                .forEach { builder.suggest(it) }
        }
        builder.build()
    }

    private fun suggestFriends(context: CommandContext<CommandSourceStack>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> = coroutineFuture {
        if (context.source.sender is Player) {
            val player = context.source.sender as Player
            module.getFriends(player.uniqueId)
                .map { main.perms.getOfflineUserAsync(it).username ?: it.toString() }
                .filter { it.lowercase().startsWith(builder.remainingLowerCase) }
                .forEach { builder.suggest(it) }
        }
        builder.build()
    }
    //endregion

    //region List Friends/Requests
    private fun listFriends(context: CommandContext<CommandSourceStack>, page: Int = 1): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val friends = module.getFriends(player.uniqueId)
        val friendsPerPage = main.conf.modules.friend.friendsPerPage
        val maxPage = friends.size / friendsPerPage + 1

        if (page !in 1..<maxPage) throw CmdErrors.pageRangeError.create(page)
        if (friends.isEmpty()) {
            player.sendMessage(msg.noFriends)
            return Command.SINGLE_SUCCESS
        }

        coroutineFuture {
            val friend = text(if (friends.size == 1) "Freund" else "Freunde", NamedTextColor.GRAY)
            val msg = text()
                .append(FriendModule.msgPrefix)
                .append(text("Deine Freundesliste:", NamedTextColor.GRAY))
                .append(newline())
                .append(text("Du hast ", NamedTextColor.GRAY))
                .append(text(friends.size, NamedTextColor.YELLOW))
                .append(friend)
                .append(text(" (", NamedTextColor.DARK_GRAY))
                .append(text("Seite ", NamedTextColor.GRAY))
                .append(text(page + 1, NamedTextColor.YELLOW))
                .append(text(" von ", NamedTextColor.GRAY))
                .append(text(maxPage, NamedTextColor.YELLOW))
                .append(text(')', NamedTextColor.DARK_GRAY))
                .append(newline())
                .append(newline())

            friends
                .paginate(page, friendsPerPage)
                .map { FriendInfo(main.server.getOfflinePlayer(it), StringFormatter.formatPlayerName(it, main.perms.getHighestRankAsync(it))) }
                .forEach { msg
                    .append(text("● ", NamedTextColor.GRAY))
                    .append(it.name)
                    .append(if (it.player.isOnline) this.msg.online else this.msg.offline)
                    .append(newline())
                }

            msg.build()
        }.runServerTaskWhenComplete(main) { message ->
            player.sendMessage(message)
        }

        return Command.SINGLE_SUCCESS
    }

    private fun listRequests(context: CommandContext<CommandSourceStack>): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val incoming = module.getIncomingRequests(player.uniqueId)
        val outgoing = module.getOutgoingRequests(player.uniqueId)

        if (incoming.isEmpty() && outgoing.isEmpty()) {
            player.sendMessage(msg.noOpenRequests)
            return Command.SINGLE_SUCCESS
        }

        coroutineFuture {
            val msg = text()
                .append(FriendModule.msgPrefix)
                .append(text("Deine Anfragen:", NamedTextColor.GRAY))
                .append(newline())
                .append(newline())

            if (incoming.isNotEmpty()) {
                incoming
                    .map { main.perms.getOfflineUserAsync(it) }
                    .forEachIndexed { i, user -> msg
                        .append(text("⬋ ", NamedTextColor.GRAY)
                            .hoverEvent(showText(text("Eingehend", NamedTextColor.GRAY)))
                        )
                        .append(StringFormatter.formatPlayerName(user.uniqueId, main.perms.getHighestRankAsync(user.uniqueId)))
                        .append(text(" ✔", NamedTextColor.GREEN, TextDecoration.BOLD)
                            .hoverEvent(showText(text("Annehmen", NamedTextColor.GREEN)))
                            .clickEvent(runCommand("/friend accept ${user.username ?: user.uniqueId}"))
                        )
                        .append(text(" | ", NamedTextColor.DARK_GRAY))
                        .append(text("✘", NamedTextColor.RED, TextDecoration.BOLD)
                            .hoverEvent(showText(text("Ablehnen", NamedTextColor.RED)))
                            .clickEvent(runCommand("/friend deny ${user.username ?: user.uniqueId}"))
                        )

                        if (i < incoming.size - 1) msg.append(newline())
                    }
            }

            if (outgoing.isNotEmpty()) {
                if (incoming.isNotEmpty()) msg.appendNewline()

                outgoing
                    .map { main.perms.getOfflineUserAsync(it) }
                    .forEachIndexed { i, user -> msg
                        .append(text("⬈ ", NamedTextColor.GRAY)
                            .hoverEvent(showText(text("Ausgehend", NamedTextColor.GRAY)))
                        )
                        .append(StringFormatter.formatPlayerName(user.uniqueId, main.perms.getHighestRankAsync(user.uniqueId)))

                        if (i < outgoing.size - 1) msg.append(newline())
                    }
            }

            msg.build()
        }.runServerTaskWhenComplete(main) { msg ->
            player.sendMessage(msg)
        }

        return Command.SINGLE_SUCCESS
    }
    //endregion

    //region Jump
    private fun jumpToFriend(context: CommandContext<CommandSourceStack>, name: String): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val target = main.server.getPlayer(name) ?: throw CmdErrors.noPlayerWithName.create()

        if (!module.hasFriend(player.uniqueId, target.uniqueId)) throw msg.noFriend.create()

        KotlinBukkitRunnable {
            val event = FriendRequestJumpEvent(player, target)
            if ((!event.callEvent() || !event.handled) && event.denyMessage == null) {
                player.sendMessage(msg.jumpFailed)
            }
        }.runTask(main) //Run the request as another task in the next tick

        return Command.SINGLE_SUCCESS
    }

    private fun suggestOnlineFriends(context: CommandContext<CommandSourceStack>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        if (context.source.sender is Player) {
            val player = context.source.sender as Player
            module.getFriends(player.uniqueId)
                .mapNotNull { main.server.getPlayer(it)?.name }
                .filter { it.lowercase().startsWith(builder.remainingLowerCase) }
                .forEach { builder.suggest(it) }
        }

        return builder.buildFuture()
    }
    //endregion

    //region Messages/Helpers
    private fun queryPlayer(arg: String) : PlayerQueryResult {
        val online = main.server.getPlayer(arg)

        if (online != null) return PlayerQueryResult(true, online.uniqueId, online.name)

        val uuid =
            try {
                UUID.fromString(arg)
            } catch (_: IllegalArgumentException) {
                null
            }
        val offline = if (uuid != null) main.server.getOfflinePlayer(uuid) else main.server.getOfflinePlayer(arg)

        return PlayerQueryResult(offline.isOnline, offline.uniqueId, offline.name ?: offline.uniqueId.toString())
    }

    data class PlayerQueryResult(val isOnline: Boolean, val uuid: UUID, val name: String)
    data class FriendInfo(val player: OfflinePlayer, val name: TextComponent)

    class Msg(private val main: Main) {
        val requestSentAlready = simpleComponentException(FriendModule.msgPrefix.asComponent().append(text("Du hast diesem Spieler bereits eine Anfrage gesendet!", NamedTextColor.RED)))
        val noIncomingRequest = simpleComponentException(FriendModule.msgPrefix.asComponent().append(text("Es gibt keine Anfrage dieses Spielers", NamedTextColor.RED)))
        val noFriend = simpleComponentException(FriendModule.msgPrefix.asComponent().append(text("Du bist nicht mit diesem Spieler befreundet", NamedTextColor.RED)))
        val alreadyFriend = simpleComponentException(FriendModule.msgPrefix.asComponent().append(text("Du bist bereits mit diesem Spieler befreundet", NamedTextColor.RED)))
        val noRequestToSelf = simpleComponentException(FriendModule.msgPrefix.asComponent().append(text("Du kannst dir selbst keine Anfrage schicken", NamedTextColor.RED)))
        val noRequestAllowed = simpleComponentException(FriendModule.msgPrefix.asComponent().append(text("Du darfst diesem Spieler keine Anfrage schicken", NamedTextColor.RED)))
        val noOpenRequests = FriendModule.msgPrefix.asComponent().append(text("Du hast keine offenen Anfragen", NamedTextColor.GRAY))
        val jumpFailed = text().append(FriendModule.msgPrefix).append(text("Du kannst nicht zu diesem Spieler springen", NamedTextColor.RED)).build() //TODO: Maybe change message

        val online = text(" (", NamedTextColor.DARK_GRAY).append(text("Online", NamedTextColor.GREEN, TextDecoration.BOLD)).append(text(')', NamedTextColor.DARK_GRAY))
        val offline = text(" (", NamedTextColor.DARK_GRAY).append(text("Offline", NamedTextColor.RED, TextDecoration.BOLD)).append(text(')', NamedTextColor.DARK_GRAY))

        val noFriends = text().append(FriendModule.msgPrefix)
            .append(text("Deine Freundesliste:", NamedTextColor.GRAY))
            .append(newline())
            .append(text("Du hast ", NamedTextColor.GRAY))
            .append(text("keine", NamedTextColor.RED, TextDecoration.BOLD, TextDecoration.UNDERLINED))
            .append(text(" Freunde ¯\\_(ツ)_/¯", NamedTextColor.GRAY))
            .build()

        fun requestSent(other: Player) = text()
            .append(FriendModule.msgPrefix)
            .append(text("Du hast ", NamedTextColor.GRAY))
            .append(StringFormatter.formatPlayerName(other, main.perms.getHighestRank(other)))
            .append(text(" eine Anfrage gesendet.", NamedTextColor.GRAY))
            .build()

        fun friendAdded(other: TextComponent) = text()
            .append(FriendModule.msgPrefix)
            .append(text("§7Du bist nun mit ", NamedTextColor.GRAY))
            .append(other)
            .append(text(" befreundet!",
                NamedTextColor.GRAY)).build()
        fun friendAdded(other: Player) = friendAdded(StringFormatter.formatPlayerName(other, main.perms.getHighestRank(other)))
        suspend fun friendAddedAsync(other: UUID) = friendAdded(StringFormatter.formatPlayerName(other, main.perms.getHighestRankAsync(other)))

        fun incomingRequestDenied(other: TextComponent) = text()
            .append(FriendModule.msgPrefix)
            .append(text("Du hast die Anfrage von ", NamedTextColor.GRAY))
            .append(other)
            .append(text(" abgelehnt.", NamedTextColor.GRAY))
            .build()
        fun incomingRequestDenied(other: User) = incomingRequestDenied(StringFormatter.formatPlayerName(other, main.perms.getHighestRank(other)))
        fun incomingRequestDenied(player: Player) = incomingRequestDenied(main.perms.getUser(player))
        suspend fun incomingRequestDeniedAsync(other: UUID) = incomingRequestDenied(main.perms.getOfflineUserAsync(other))

        fun outgoingRequestDenied(other: Player) = text()
            .append(FriendModule.msgPrefix)
            .append(text("Der Spieler ", NamedTextColor.GRAY))
            .append(StringFormatter.formatPlayerName(other, main.perms.getHighestRank(other)))
            .append(text(" hat deine Freundschaftsanfrage abgelehnt.", NamedTextColor.GRAY))
            .build()

        fun friendRemoved(other: TextComponent) = text()
            .append(FriendModule.msgPrefix)
            .append(text("Du bist nun nicht mehr mit ", NamedTextColor.GRAY))
            .append(other)
            .append(text(" befreundet!", NamedTextColor.GRAY))
            .build()
        fun friendRemoved(other: Player) = friendRemoved(StringFormatter.formatPlayerName(other, main.perms.getHighestRank(other)))
        suspend fun friendRemovedAsync(other: UUID) = friendRemoved(StringFormatter.formatPlayerName(other, main.perms.getHighestRankAsync(other)))
    }
    //endregion
}