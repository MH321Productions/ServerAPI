package io.github.mh321productions.serverapi.util.events

import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * A simple Kotlin wrapper around a Bukkit [Event] for easier usage
 *
 * @author 321Productions
 */
abstract class KotlinEvent : Event() {

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        @Suppress("unused")
        fun getHandlerList() = handlerList
    }

    override fun getHandlers() = handlerList
}