package de._321productions.pixelgames.util.geometry.areas

import de._321productions.pixelgames.util.geometry.Area
import de._321productions.pixelgames.util.geometry.minus
import de._321productions.pixelgames.util.geometry.plus
import org.bukkit.util.Vector

/**
 * A simple implementation of a 3D rectangular shape
 *
 * @param v1 One corner point
 * @param v2 The other corner point
 *
 * @author 321Productions
 */
class RectangleArea(v1: Vector, v2: Vector) : Area {

    /**
     * A simple implementation of a 3D rectangular shape
     *
     * @param center The center point
     * @param dx The radius at the x-axis
     * @param dy The radius at the y-axis
     * @param dz The radius at the z-axis
     *
     * @author 321Productions
     */
    constructor(center: Vector, dx: Double, dy: Double, dz: Double) : this(center - Vector(dx, dy, dz), center + Vector(dx, dy, dz))

    /**
     * A simple implementation of a 3D rectangular shape
     *
     * @param center The center point
     * @param radius The radius across all dimensions
     *
     * @author 321Productions
     */
    constructor(center: Vector, radius: Double) : this(center, radius, radius, radius)

    val v1 = Vector.getMinimum(v1, v2)
    val v2 = Vector.getMaximum(v1, v2)

    override infix operator fun contains(vec: Vector): Boolean {
        return (
            vec.x in v1.x .. v2.x &&
            vec.y in v1.y .. v2.y &&
            vec.z in v1.z .. v2.z
        )
    }
}