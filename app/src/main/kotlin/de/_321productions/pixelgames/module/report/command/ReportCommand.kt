package de._321productions.pixelgames.module.report.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import com.mojang.brigadier.tree.LiteralCommandNode
import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.command.CmdErrors
import de._321productions.pixelgames.command.CmdErrors.simpleComponentException
import de._321productions.pixelgames.command.CommandProvider
import de._321productions.pixelgames.module.report.ReportModule
import de._321productions.pixelgames.module.report.ReportModuleImpl
import de._321productions.pixelgames.util.permissions.DefaultRank
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands.argument
import io.papermc.paper.command.brigadier.Commands.literal
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import java.util.concurrent.CompletableFuture

class ReportCommand(private val main: Main, private val api: ApiImpl, private val module: ReportModuleImpl): CommandProvider {

    override val command: LiteralCommandNode<CommandSourceStack> = literal("report")
        .requires { it.sender is Player && it.sender.hasPermission("api.report.use") }
        .then(argument("player", StringArgumentType.word())
            .suggests(::suggestPlayersInGame)
            .then(argument("reason", StringArgumentType.word())
                .suggests(::suggestReasons)
                .executes { reportPlayer(it, StringArgumentType.getString(it, "player"), StringArgumentType.getString(it, "reason")) }
            )
        )
        .build()

    override val description = "Meldet einen Spieler aufgrund eines Fehlverhaltens"
    override val aliases = listOf("rp")

    private fun reportPlayer(context: CommandContext<CommandSourceStack>, target: String, reason: String): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val target = main.server.getPlayer(target) ?: throw noReportPlayer.create()
        val type = module.getReason(reason) ?: throw noReportType.create()
        val sub1 = api.getControllingPlugin(player)
        val sub2 = api.getControllingPlugin(target)

        if (sub1 !== sub2 || player.world !== target.world) throw noReportPlayer.create()
        else if (type.subPlugin !== sub1 && !type.isStandard) throw noReportType.create()

        module.registerEntry(target, player, type)
        player.sendMessage(reportSuccess)

        val toMods = text()
            .append(ReportModule.prefix)
            .append(text("Der Spieler ", NamedTextColor.GRAY))
            .append(text(player.name, NamedTextColor.YELLOW))
            .append(text(" hat den Spieler ", NamedTextColor.GRAY))
            .append(text(target.name, NamedTextColor.YELLOW))
            .append(text(" für ", NamedTextColor.GRAY))
            .append(text(type.name, NamedTextColor.DARK_RED))
            .append(text(" reportet!", NamedTextColor.GRAY))
            .build()

        //Send the info message to supporters and higher
        main.server.onlinePlayers
            .filter { main.perms.hasRank(it, DefaultRank.Sup) }
            .forEach { it.sendMessage(toMods) }

        return Command.SINGLE_SUCCESS
    }

    private fun suggestPlayersInGame(context: CommandContext<CommandSourceStack>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        if (context.source.sender is Player) {
            val player = context.source.sender as Player
            val sub = main.api.getControllingPlugin(player)

            (sub?.getPlayersRelativeTo(player, SubPlugin.PlayerFilter.AllRegistered) ?: player.world.players)
                .filter { it.name.startsWith(builder.remainingLowerCase, true) }
                .forEach { builder.suggest(it.name) } //TODO: Maybe use nicknames
        }

        return builder.buildFuture()
    }

    private fun suggestReasons(context: CommandContext<CommandSourceStack>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        if (context.source.sender is Player) {
            val player = context.source.sender as Player
            val sub = api.getControllingPlugin(player)

            module.getReasons(sub)
                .filter { it.name.startsWith(builder.remainingLowerCase, true) }
                .forEach { builder.suggest(it.name) }
        }

        return builder.buildFuture()
    }

    companion object {
        private val noReportPlayer = simpleComponentException(ReportModule.prefix.asComponent().append(text("Der Spieler existiert nicht oder kann hier nicht reportet werden!", NamedTextColor.RED)))
        private val noReportType = simpleComponentException(ReportModule.prefix.asComponent().append(text("Der Grund existiert nicht oder kann hier nicht benutzt werden!", NamedTextColor.RED)))
        private val reportSuccess = ReportModule.prefix.asComponent().append(text("Dein Report wurde erfolgreich abgeschickt", NamedTextColor.GRAY))
    }
}