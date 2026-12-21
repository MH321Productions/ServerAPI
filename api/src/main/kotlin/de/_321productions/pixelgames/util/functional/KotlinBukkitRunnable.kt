package de._321productions.pixelgames.util.functional

import org.bukkit.scheduler.BukkitRunnable

/**
 * A functional implementation of the [BukkitRunnable] class
 * @param func The code to run with `this` as parameter
 * @see BukkitRunnable
 * @author 321Productions
 */
class KotlinBukkitRunnable(val func: (obj : KotlinBukkitRunnable) -> Unit) : BukkitRunnable() {
    override fun run() {
        func(this)
    }
}