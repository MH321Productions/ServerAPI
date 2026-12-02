package io.github.mh321productions.serverapi.module.party.events

import io.github.mh321productions.serverapi.module.party.Party
import io.github.mh321productions.serverapi.util.trigger.Trigger

class PartyRequestJoinEvent(val party: Party, trigger: Trigger) : RequestJoinEvent(trigger)