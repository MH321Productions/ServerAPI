package io.github.mh321productions.serverapi.util.geometry

import org.bukkit.util.Vector

infix operator fun Vector.plus(other: Vector): Vector = add(other)
infix operator fun Vector.minus(other: Vector): Vector = subtract(other)
infix operator fun Vector.times(other: Vector): Vector = multiply(other)
infix operator fun Vector.div(other: Vector): Vector = divide(other)

infix operator fun Vector.times(other: Int): Vector = multiply(other)
infix operator fun Vector.times(other: Float): Vector = multiply(other)
infix operator fun Vector.times(other: Double): Vector = multiply(other)

infix operator fun Vector.div(other: Int): Vector = multiply(1.0 / other)
infix operator fun Vector.div(other: Float): Vector = multiply(1.0 / other)
infix operator fun Vector.div(other: Double): Vector = multiply(1.0 / other)