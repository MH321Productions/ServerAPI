package de._321productions.pixelgames.command

import com.mojang.brigadier.tree.LiteralCommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack

/**
 * A small interface to provide a Brigadier command tree
 *
 * @author 321Productions
 */
interface CommandProvider {
    val command: LiteralCommandNode<CommandSourceStack>
    val description: String?
        get() = null

    val aliases: List<String>
        get() = emptyList()
}