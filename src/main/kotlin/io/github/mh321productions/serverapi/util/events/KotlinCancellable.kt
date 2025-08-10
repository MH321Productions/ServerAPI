package io.github.mh321productions.serverapi.util.events

import org.bukkit.event.Cancellable

interface KotlinCancellable : Cancellable {

    var isCancelled: Boolean

    override fun isCancelled() = isCancelled
    override fun setCancelled(cancel: Boolean) {
        isCancelled = cancel
    }
}