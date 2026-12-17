package de._321productions.pixelgames.util.geometry.areas

import de._321productions.pixelgames.util.geometry.Area
import org.bukkit.util.Vector

/**
 * A simple [Area] implementation with a sphere
 *
 * @param center The center point
 * @param radius The sphere's radius
 *
 * @author 321Productions
 */
class SphereArea(val center: Vector, val radius: Double) : Area {

    private val radiusSquared = radius * radius

    override infix operator fun contains(vec: Vector) = center.distanceSquared(vec) <= radiusSquared
}