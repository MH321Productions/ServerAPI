package de._321productions.pixelgames.util.trigger

import de._321productions.pixelgames.util.events.KotlinEvent
import org.bukkit.entity.Player

/**
 * This event fires when a [Trigger] triggers
 *
 * @param player The triggering player
 * @param trigger The trigger triggered by [player]
 *
 * @author 321Productions
 */
class TriggerEvent(val player: Player, val trigger: Trigger) : KotlinEvent()