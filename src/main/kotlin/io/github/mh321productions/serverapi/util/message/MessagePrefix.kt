package io.github.mh321productions.serverapi.util.message

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentLike
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration

/**
 * Diese Klasse definiert ein Präfix, welches vom [MessageFormatter] <br></br>
 * verwendet wird, um Chat-Messages an Spieler zu vereinheitlichen. <br></br>
 * Jedes Sub-Plugin kann eigene Präfixe erstellen und ohne Registrierung <br></br>
 * direkt nutzen.
 * @author 321Productions
 */

/**
 * This class defines a reusable prefix to standardize chat and plugin messages.
 * Each sub-plugin can create own prefixes and use those directly.
 *
 * It implements the [ComponentLike] interface so that it can be appended
 *
 * @author 321Productions
 */
class MessagePrefix(content: Component, format: PrefixFormat): ComponentLike {
    
    val prefix = when(format) {
        PrefixFormat.Main -> content.append(mainFormat)
        PrefixFormat.Secondary -> secondaryFormatBegin.append(content).append(secondaryFormatEnd)
        PrefixFormat.None -> content.append(plainFormat)
    }

    override fun asComponent() = prefix

    enum class PrefixFormat {
        /**
         * A main prefix like the ones commonly sent in chats: `<prefix> §8» `
         */
        Main,

        /**
         * A secondary prefix, which mostly gets combined with other prefixes: `§8[<prefix>§8]`
         */
        Secondary,

        /**
         * No formatting
         */
        None
    }

    companion object {
        private val mainFormat = Component.text("» ", NamedTextColor.DARK_GRAY)
        private val secondaryFormatBegin = Component.text("[", NamedTextColor.DARK_GRAY)
        private val secondaryFormatEnd = Component.text("] ", NamedTextColor.DARK_GRAY)
        private val plainFormat = Component.text("")

        /**
         * The Server-Prefix: <br></br>
         * <span style="color: #5555FF">Server</span> <span style="color: #555555">» </span>...
         */
        @JvmField
        val Server = MessagePrefix(Component.text("Server", NamedTextColor.BLUE), PrefixFormat.Main)

        /**
         * The `[+]`-Prefix: <br></br>
         * <span style="color: #555555">&lbrack;</span><span style="color:#55FF55; font-weight:bold">+</span><span style="color: #555555">&rbrack;</span> ...
         */
        @JvmField
        val Plus = MessagePrefix(Component.text("+", NamedTextColor.GREEN, TextDecoration.BOLD), PrefixFormat.Secondary)

        /**
         * The `[-]`-Prefix: <br></br>
         * <span style="color: #555555">&lbrack;</span><span style="color:#FF5555; font-weight:bold">-</span><span style="color: #555555">&rbrack;</span> ...
         */
        @JvmField
        val Minus = MessagePrefix(Component.text("-", NamedTextColor.RED, TextDecoration.BOLD), PrefixFormat.Secondary)

        /**
         * An empty prefix
         */
        @JvmField
        val Plain = MessagePrefix(Component.text(""), PrefixFormat.None)
    }

    /*val simplePrefix: String = when (format) {
        PrefixFormat.Main -> prefix + mainFormat
        PrefixFormat.Secondary -> String.format(secondaryFormat, prefix)
        else -> prefix
    }

    val spigotPrefix: BaseComponent = TextComponent(simplePrefix)*/
}
