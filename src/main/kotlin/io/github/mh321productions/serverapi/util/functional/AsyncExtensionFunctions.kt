package io.github.mh321productions.serverapi.util.functional

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.future.future
import org.bukkit.plugin.Plugin
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

/**
 * Start a [CoroutineScope] for async operations in an IO Thread
 *
 * @param T The return type of the [action]
 * @param action The code to be executed in a suspended context
 * @return The Coroutine as a [CompletableFuture]
 * @author 321Productions
 */
fun <T> coroutineFuture(action: suspend () -> T): CompletableFuture<T> =
    CoroutineScope(Dispatchers.IO).future {
        action()
    }

/**
 * When the [CompletableFuture] is finished, execute the given action as a synchronous Bukkit Task at the next tick
 *
 * @param T The return type of the future
 * @param action The action to run when the future is finished, with its returned [T] value as input
 * @param plugin The [Plugin] to register the task with
 * @see org.bukkit.scheduler.BukkitScheduler.runTask
 * @author 321Productions
 */
fun <T> CompletableFuture<T>.runServerTaskWhenComplete(plugin: Plugin, action: (T) -> Unit) {
    val executor = Executor { runnable -> plugin.server.scheduler.runTask(plugin, runnable) }
    thenAcceptAsync(action, executor)
}