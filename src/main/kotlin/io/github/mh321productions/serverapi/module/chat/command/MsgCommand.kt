package io.github.mh321productions.serverapi.module.chat.command

import io.github.mh321productions.serverapi.Main
import io.github.mh321productions.serverapi.api.APIImplementation
import io.github.mh321productions.serverapi.command.APISubCommand
import io.github.mh321productions.serverapi.util.message.MessageBuilder
import io.github.mh321productions.serverapi.util.message.MessageFormatter.sendMessage
import io.github.mh321productions.serverapi.util.message.MessageFormatter.sendSimpleMessage
import io.github.mh321productions.serverapi.util.message.MessagePrefix
import io.github.mh321productions.serverapi.util.message.MessagePrefix.PrefixFormat
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import net.md_5.bungee.api.chat.TextComponent
import org.bukkit.ChatColor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

/**
 * Die gesendete Nachricht ist:
 *
 * `§3MSG §8>> <Von mit Rangfarbe> §8➜ <Zu mit Rangfarbe>§8: §f<Nachricht>`
 */
class MsgCommand(plugin: Main, api: APIImplementation) : APISubCommand(plugin, api) {

    companion object {
        private val prefix = MessagePrefix(Component.text("MSG", NamedTextColor.DARK_AQUA), PrefixFormat.Main)
        private val arrow = Component.text(" ➜ ", NamedTextColor.DARK_GRAY)
        private val dp = Component.text(": ", NamedTextColor.DARK_GRAY)
    }

    private val perms = api.permissionHandler

    override fun executeIntern(sender: CommandSender, isPlayer: Boolean, args: List<String>): Boolean {
        if (args.size < 2) {
            sendSimpleMessage(sender, StdMessages.argsTooFew)
            return false
        }

        val target = plugin.server.getPlayer(args.first())
        if (target == null) {
            sendSimpleMessage(sender, StdMessages.noPlayerWithName)
            return true
        }

        val builder = Component.text().append(prefix)

        //Absender
        if (isPlayer) {
            val p = sender as Player
            builder.append(LegacyComponentSerializer.legacySection().deserialize(perms.getHighestRank(p).color + p.name))
        } else {
            builder.append(Component.text("Server: ${sender.name}", NamedTextColor.BLUE))
        }


        //Pfeil und Ziel
        builder
            .append(arrow)
            .append(LegacyComponentSerializer.legacySection().deserialize(perms.getHighestRank(target).color + target.name))
            .append(dp)


        //Message
        for (i in 1 until args.size) builder.append(Component.text("${args[i]} "))

        val msg = builder.build()

        target.sendMessage(msg)
        sender.sendMessage(msg)

        return true
    }

    override fun tabIntern(sender: CommandSender, isPlayer: Boolean, args: List<String>): List<String> {
        if (args.size == 1) return tabPlayers(args.first())

        return emptyList
    }
}
