package io.github.mh321productions.serverapi.module.party.events

import io.github.mh321productions.serverapi.util.trigger.Trigger
import org.bukkit.entity.Player

class PlayerRequestJoinEvent(val player: Player, trigger: Trigger) : RequestJoinEvent(trigger)