package io.github.mh321productions.serverapi.util.trigger.triggers

import io.github.mh321productions.serverapi.util.trigger.AbstractTrigger
import org.bukkit.Location
import org.bukkit.event.EventHandler
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.plugin.Plugin

/**
 * A simple Trigger which fires when the player clicks or steps on a given block
 */
class BlockClickTrigger(val loc: Location, val action: Action, override val hint: String, plugin: Plugin) : AbstractTrigger(plugin) {

    @EventHandler
    fun onClick(e: PlayerInteractEvent) {
        val eventLoc = e.clickedBlock?.location ?: e.player.location
        if (eventLoc == loc && e.action == action) trigger(e.player)
    }
}