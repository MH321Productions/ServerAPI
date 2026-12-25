package de._321productions.pixelgames.module.nick.command

import com.mojang.brigadier.Command
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.tree.LiteralCommandNode
import de._321productions.pixelgames.command.CmdErrors
import de._321productions.pixelgames.command.CommandProvider
import de._321productions.pixelgames.module.nick.NickModule
import de._321productions.pixelgames.module.nick.NickModuleImpl
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands.literal
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player

class UnNickCommand(private val module: NickModuleImpl): CommandProvider {

    override val command: LiteralCommandNode<CommandSourceStack> = literal("unnick")
        .requires { it.sender is Player && it.sender.hasPermission("api.nick.unnick") }
        .executes { removeNick(it) }
        .build()

    override val description = "Nimmt einem Spieler einen Nickname wieder weg"

    private fun removeNick(context: CommandContext<CommandSourceStack>): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        module.removeNick(player)

        player.sendMessage(text()
            .append(NickModule.msgPrefix)
            .append(text("Dein Minecraft ", NamedTextColor.GRAY))
            .append(text("Skin", NamedTextColor.DARK_AQUA))
            .append(text(" und dein ", NamedTextColor.GRAY))
            .append(text("Spielername", NamedTextColor.DARK_AQUA))
            .append(text(" sind wieder ", NamedTextColor.GRAY))
            .append(text("sichtbar", NamedTextColor.GREEN))
            .append(text("!", NamedTextColor.GRAY))
            .build()
        )

        return Command.SINGLE_SUCCESS
    }
}