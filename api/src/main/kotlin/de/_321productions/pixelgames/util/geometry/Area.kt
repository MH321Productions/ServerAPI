package de._321productions.pixelgames.util.geometry

import de._321productions.pixelgames.util.trigger.triggers.AreaTrigger
import de._321productions.pixelgames.util.geometry.areas.SphereArea
import de._321productions.pixelgames.util.geometry.areas.RectangleArea
import org.bukkit.Location
import org.bukkit.util.Vector

/**
 * An abstract area with only one function: Does it contain the given vector?
 *
 * It can be used by [triggers][AreaTrigger].
 *
 * Implementations can define any arbitrary area, like [rectangular blocks][RectangleArea]
 * or [spheres][SphereArea]
 *
 * @author 321Productions
 */
interface Area {

    infix operator fun contains(vec: Vector): Boolean
    infix operator fun contains(loc: Location) = contains(loc.toVector())
}