package de._321productions.pixelgames.util.trigger.triggers

import de._321productions.pixelgames.util.geometry.Area
import de._321productions.pixelgames.util.trigger.AbstractTrigger
import org.bukkit.World
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.plugin.Plugin

/**
 * Triggers which fire when a player is inside a given area
 *
 * @author 321Productions
 */
object AreaTrigger {

    /**
     * This trigger only fires once when a player **enters** the area and can only fire again when a player leaves the area and re-enters.
     *
     * @author 321Productions
     */
    class Toggle(val world: World, val area: Area, override val hint: String, plugin: Plugin) : AbstractTrigger(plugin) {

        private val playersInArea = mutableSetOf<Player>()

        @EventHandler
        fun onPlayerMove(event: PlayerMoveEvent) {
            val player = event.player
            val pos = player.location

            if (pos.world == world && pos in area) {
                if (!playersInArea.contains(player)) {
                    playersInArea.add(player)
                    trigger(player)
                }
            } else if (playersInArea.contains(player)) {
                playersInArea.remove(player)
            }
        }

    }

    /**
     * This trigger always fires whenever a player enters/moves inside the area
     *
     * @author 321Productions
     */
    class Always(val world: World, val area: Area, override val hint: String, plugin: Plugin) : AbstractTrigger(plugin) {
        @EventHandler
        fun onPlayerMove(event: PlayerMoveEvent) {
            val pos = event.player.location

            if (pos.world == world && pos in area) trigger(event.player)
        }
    }
}