package de._321productions.pixelgames.util.trigger

import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * This event fires when a [Trigger] triggers
 *
 * @param player The triggering player
 * @param trigger The trigger triggered by [player]
 *
 * @author 321Productions
 */
class TriggerEvent(val player: Player, val trigger: Trigger) : Event() {
    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        @Suppress("unused")
        fun getHandlerList() = handlerList
    }

    override fun getHandlers() = handlerList
}