package de._321productions.pixelgames.util.trigger

import org.bukkit.entity.Player

interface Trigger {

    /**
     * An id-like string which can be used to quickly identify the trigger.
     */
    val hint: String

    fun trigger(p: Player)
}