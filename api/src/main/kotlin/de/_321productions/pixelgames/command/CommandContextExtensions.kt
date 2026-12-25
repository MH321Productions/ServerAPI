package de._321productions.pixelgames.command

import com.mojang.brigadier.context.CommandContext
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import org.bukkit.entity.Player

/**
 * Helper function for [CommandContext.getArgument] with reified types.
 *
 * This enables You to write
 * ```kotlin
 * getArgument<PlayerSelectorArgumentResolver>(name)
 * ```
 * instead of
 * ```kotlin
 * getArgument(name, PlayerSelectorArgumentResolver::class.java)
 * ```
 */
inline fun <reified T> CommandContext<CommandSourceStack>.getArgument(name: String): T = getArgument(name, T::class.java)

/**
 * Gets and resolves the [ArgumentTypes.player] argument type directly
 */
fun CommandContext<CommandSourceStack>.resolvePlayerArgument(name: String): Player = getArgument<PlayerSelectorArgumentResolver>(name).resolve(source).first()

/**
 * Gets and resolves the [ArgumentTypes.players] argument type directly
 */
fun CommandContext<CommandSourceStack>.resolvePlayersArgument(name: String): List<Player> = getArgument<PlayerSelectorArgumentResolver>(name).resolve(source)