package de._321productions.pixelgames.module

import de._321productions.pixelgames.api.ServerAPI
import de._321productions.pixelgames.api.SubPlugin

/**
 * The super class of all API modules. Access them via [ServerAPI].
 *
 * When You want to use a module, register Your sub-plugin with [registerSubPlugin].
 * This has to be done for each module.
 * Optionally, You can provide a callback which gets called when the module unloads (this should normally only happen when the server stops).
 *
 * @author 321Productions
 */
interface Module {

    val type: ModuleType<out Module>
    val initialized: Boolean

    /**
     * Register a sub-plugin with the module (i.e. indicate that You want to use it).
     * @param sub The sub-plugin
     * @param func The module stop callback (can be empty)
     * @return Whether the registration was successful (the sub-plugins gets removed otherwise)
     */
    fun registerSubPlugin(sub: SubPlugin, func: () -> Unit = {}): Boolean

    /**
     * Removes a registered sub-plugin (only if it was registered before)
     * @param sub The sub-plugin
     */
    fun unregisterSubPlugin(sub: SubPlugin)
}