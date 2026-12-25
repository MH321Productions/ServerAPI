package de._321productions.pixelgames.util.events

import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * A simple Kotlin implementation of a Bukkit [Event] for reference.
 *
 * **This class is not extendable and only serves for reference!**
 *
 * To write your own [Event] in Kotlin, simply copy the companion object and the [getHandlers] function in your class.
 *
 * @author 321Productions
 */
sealed class KotlinEvent : Event() {

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        @Suppress("unused")
        fun getHandlerList() = handlerList
    }

    override fun getHandlers() = handlerList
}