package de._321productions.pixelgames.module.realtime

import de._321productions.pixelgames.module.Module
import org.bukkit.World

/**
 * The Realtime Module allows worlds to set their in-game time to reflect the real-world time
 *
 * @author 321Productions
 */
interface RealtimeModule : Module {

    /**
     * Add a world to the module
     *
     * @param world The world to be added
     *
     * @author 321Productions
     */
    fun addWorld(world: World)

    /**
     * Add multiple worlds to the module
     *
     * @param worlds The worlds to be added
     *
     * @author 321Productions
     */
    fun addWorld(worlds: List<World>)

    /**
     * Remove a world from the module. This doesn't change the worlds' timing settings.
     *
     * @param world The world to remove
     *
     * @author 321Productions
     */
    fun removeWorld(world: World)

    /**
     * Remove multiple worlds from the module. This doesn't change the worlds' timing settings.
     *
     * @param worlds The worlds to remove
     *
     * @author 321Productions
     */
    fun removeWorld(worlds: List<World>)
}