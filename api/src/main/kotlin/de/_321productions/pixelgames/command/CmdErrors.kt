package de._321productions.pixelgames.command

import com.mojang.brigadier.exceptions.DynamicCommandExceptionType
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import de._321productions.pixelgames.util.message.MessagePrefix
import io.papermc.paper.command.brigadier.MessageComponentSerializer.message
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor

/**
 * A collection of commonly used command errors
 * @author 321Productions
 */
object CmdErrors {
    @JvmField
    val onlyPlayers = simpleComponentException(MessagePrefix.Server.asComponent().append(text("Nur Spieler dürfen diesen Command ausführen")))

    @JvmField
    val argsTooFew = simpleComponentException(MessagePrefix.Server.asComponent().append(text("Zu wenig Argumente!", NamedTextColor.RED)))

    @JvmField
    val argsTooMuch = simpleComponentException(MessagePrefix.Server.asComponent().append(text("Zu viele Argumente!", NamedTextColor.RED)))

    @JvmField
    val noPlayerWithName = simpleComponentException(MessagePrefix.Server.asComponent().append(text("Es existiert kein Spieler mit diesem Namen!", NamedTextColor.RED)))

    @JvmField
    val noWorldWithName = simpleComponentException(MessagePrefix.Server.asComponent().append(text("Es existiert keine Welt mit diesem Namen!", NamedTextColor.RED)))

    @JvmField
    val noPermission = simpleComponentException(MessagePrefix.Server.asComponent().append(text("Du darfst diesen Befehl nicht ausführen!", NamedTextColor.RED)))

    @JvmField
    val pageRangeError = dynamicComponentException { maxPage -> MessagePrefix.Server.asComponent().append(text("Die Seite muss zwischen 1 und $maxPage liegen", NamedTextColor.RED)) }

    @JvmStatic
    fun simpleComponentException(content: Component) = SimpleCommandExceptionType(message().serialize(content))

    @JvmStatic
    fun dynamicComponentException(function: (Any) -> Component) = DynamicCommandExceptionType { message().serialize(function(it)) }
}