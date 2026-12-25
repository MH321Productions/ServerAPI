package de._321productions.pixelgames.module.nick

import de._321productions.pixelgames.module.Module
import de._321productions.pixelgames.util.message.MessagePrefix
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player

/**
 * The Nick Module handles the nicknames of players.
 *
 * @author 321Productions
 */
interface NickModule : Module {

    companion object {
        @JvmField
        val msgPrefix = MessagePrefix(Component.text("NickSystem", NamedTextColor.BLUE), MessagePrefix.PrefixFormat.Main)
    }

    /**
     * Queries whether a player is nicked
     *
     * @param player The player to query
     * @return Whether the player is nicked
     *
     * @author 321Productions
     */
    fun isPlayerNicked(player: Player): Boolean

    /**
     * Queries the nickname of a player (or its normal name when not nicked)
     *
     * @param player The player to query
     * @return The nickname of the player or its normal name
     *
     * @author 321Productions
     */
    fun getNickname(player: Player): Component

    /**
     * Adds or modifies a player's nickname
     *
     * @param player The player to set the nickname
     * @param nickname The new nickname
     *
     * @author 321Productions
     */
    fun addNick(player: Player, nickname: Component)

    /**
     * Removes a player's nickname. Does nothing when player isn't nicked
     *
     * @param player The player to remove the nickname from
     *
     * @author 321Productions
     */
    fun removeNick(player: Player)
}