package de._321productions.pixelgames.util.message

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentLike
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer

/**
 * Deserializes this string as a [TextComponent] using the `&` character
 * to escape the color and styling codes
 *
 * @return The deserialized component
 *
 * @author 321Productions
 */
fun String.asAmpersandTextComponent(): TextComponent = LegacyComponentSerializer.legacyAmpersand().deserialize(this)

/**
 * Deserializes this string as a [TextComponent] using the `§` character
 * to escape the color and styling codes
 *
 * @return The deserialized component
 *
 * @author 321Productions
 */
fun String.asSectionTextComponent(): TextComponent = LegacyComponentSerializer.legacySection().deserialize(this)

infix operator fun Component.plus(like: ComponentLike): Component = append(like)
infix operator fun TextComponent.plus(like: ComponentLike): TextComponent = append(like)