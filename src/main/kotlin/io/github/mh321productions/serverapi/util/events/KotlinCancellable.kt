package io.github.mh321productions.serverapi.util.events

import org.bukkit.event.Cancellable

interface KotlinCancellable : Cancellable {

    var ktCancelled: Boolean

    override fun isCancelled() = ktCancelled
    override fun setCancelled(cancel: Boolean) {
        ktCancelled = cancel
    }
}