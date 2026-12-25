package de._321productions.pixelgames.module.friend.event

import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.util.events.KotlinCancellable
import net.kyori.adventure.text.TextComponent
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * This event resembles the request of a friend to "jump" to another friend.
 * It gets sent by the API.
 *
 * Implementation guide for sub-plugins:
 *
 * 1. Check if you [control][SubPlugin.isPlayerInGame] the [target]. **If not, ignore this event**
 * 2. Set the [handled] variable to `true` to indicate to the API that this event gets processed at all
 * 3. Check if you **want** to let the [requestingPlayer] join your game (as a player, spectator, etc.). You can decline the event for any arbitrary reason
 *      - **Accept**: Add the [requestingPlayer] into your game (according to your rules), optionally send them a message like "You are getting teleported"
 *      - **Deny**: [Cancel][setCancelled] the event, optionally set a [denyMessage] (If you don't, a standard deny message will be sent by the API)
 *
 * @param requestingPlayer The friend requesting the jump
 * @param target The friend requested to jump to
 *
 * @author 321Productions
 */
class FriendRequestJumpEvent(val requestingPlayer: Player, val target: Player) : Event(), KotlinCancellable {

    /**
     * The optional deny message, otherwise a standard message gets sent by the server
     */
    var denyMessage: TextComponent? = null

    /**
     * This indicated whether this event got processed by a sub-plugin.
     *
     * If it is not set, the API will send a standard error message to the [requestingPlayer]
     */
    var handled: Boolean = false

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        @Suppress("unused")
        fun getHandlerList() = handlerList
    }

    override fun getHandlers() = handlerList
    override var ktCancelled = false
}