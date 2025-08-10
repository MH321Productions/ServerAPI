package io.github.mh321productions.serverapi.util.events

import org.bukkit.event.Event
import org.bukkit.event.HandlerList

abstract class KotlinEvent : Event() {

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        @Suppress("unused")
        fun getHandlerList() = handlerList
    }

    override fun getHandlers() = handlerList
}