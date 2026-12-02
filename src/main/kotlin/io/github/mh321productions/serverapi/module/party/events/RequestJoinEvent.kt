package io.github.mh321productions.serverapi.module.party.events

import io.github.mh321productions.serverapi.util.events.KotlinCancellable
import io.github.mh321productions.serverapi.util.events.KotlinEvent
import io.github.mh321productions.serverapi.util.trigger.Trigger

abstract class RequestJoinEvent(val trigger: Trigger) : KotlinEvent(), KotlinCancellable {
    override var ktCancelled = false

    var customDenyMessage: String? = null
}