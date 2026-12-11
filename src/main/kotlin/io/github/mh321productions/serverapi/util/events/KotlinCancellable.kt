package io.github.mh321productions.serverapi.util.events

import org.bukkit.event.Cancellable

/**
 * A simple Kotlin wrapper for the [Cancellable] interface
 */
interface KotlinCancellable : Cancellable {

    /**
     * Implementors have to implement this as a variable
     */
    var ktCancelled: Boolean

    override fun isCancelled() = ktCancelled
    override fun setCancelled(cancel: Boolean) {
        ktCancelled = cancel
    }
}