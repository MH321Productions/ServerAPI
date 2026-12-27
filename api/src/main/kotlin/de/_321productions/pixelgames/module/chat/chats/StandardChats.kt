package de._321productions.pixelgames.module.chat.chats

import de._321productions.pixelgames.api.ServerAPI
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.module.chat.Chat
import de._321productions.pixelgames.util.formatting.StringFormatter
import de._321productions.pixelgames.util.message.MessagePrefix
import de._321productions.pixelgames.util.permissions.Rank
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.World
import org.bukkit.entity.Player
import kotlin.experimental.or

/**
 * Eine abstrakte Subklasse von [AbstractChat], die Präfixfunktionalität hinzufügt
 * @see MessagePrefix
 *
 * @author 321Productions
 */
abstract class PrefixChat(flags: Byte, name: String, private val prefix: List<MessagePrefix>) : AbstractChat(flags, name) {

    override fun formatMessage(player: Player, message: String): TextComponent {
        val builder = text().append(prefix)
        formatAfterPrefix(builder, message, player)
        return builder.build()
    }

    protected abstract fun formatAfterPrefix(builder: TextComponent.Builder, message: String, player: Player)
}

/**
 * Eine abstrakte Subklasse von [PrefixChat], die den normalen Chat nachbaut. <br/>
 * @author 321Productions
 */
abstract class StandardChat(flags: Byte, name: String, prefix: List<MessagePrefix>, protected val api: ServerAPI) : PrefixChat(flags, name, prefix) {

    protected val perms = api.permissionHandler

    override fun formatAfterPrefix(builder: TextComponent.Builder, message: String, player: Player) {
        val r: Rank = perms.getHighestRank(player)
        builder
            .append(StringFormatter.formatPlayerName(player, r))
            .append(text(": ", NamedTextColor.DARK_GRAY))
            .append(text(message))
    }
}

/**
 * Eine Chatimplementation, die einen Weltchat nachbaut. <br/>
 * Bei den Flags wird [Flags.removeOnWorldChange] automatisch gesetzt.
 * @author 321Productions
 *
 */
open class WorldChat(flags: Byte, name: String, prefixes: List<MessagePrefix>, api: ServerAPI, private val world: World)
    : StandardChat(flags or Chat.Flags.removeOnWorldChange, name, prefixes, api) {

    override fun canSee(player: Player): Boolean {
        return if (checkFlag(Chat.Flags.forceChat)) false else (player.world == world)
    }

    override fun canJoin(player: Player): Boolean {
        return player.world == world
    }
}

open class PluginChat(flags: Byte, name: String, prefixes: List<MessagePrefix>, api: ServerAPI, private val sub: SubPlugin)
    : StandardChat(flags, name, prefixes, api) {

    override fun canSee(player: Player): Boolean {
        return if (checkFlag(Chat.Flags.forceChat)) false else sub.isPlayerInGame(player)
    }

    override fun canJoin(player: Player): Boolean {
        return sub.isPlayerInGame(player)
    }
}

/**
 * Eine [SubPlugin]-Subklasse, die die Flags [Flags.forceChat] und <br></br>
 * [Flags.removeOnWorldChange] automatisch setzt, um einen Totenchat <br></br>
 * zu implementieren
 * @author 321Productions
 */
open class DeathChat(name: String, prefixes: List<MessagePrefix>, api: ServerAPI, sub: SubPlugin) :
    PluginChat(Chat.Flags.forceChat or Chat.Flags.removeOnWorldChange, name, prefixes, api, sub)