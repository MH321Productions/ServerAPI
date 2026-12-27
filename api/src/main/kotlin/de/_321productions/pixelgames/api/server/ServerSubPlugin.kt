package de._321productions.pixelgames.api.server

import de._321productions.pixelgames.api.SubPlugin

/**
 * The API itself implements a [SubPlugin] for various tasks
 * (such as registering the standard report reasons).
 *
 * You can obtain it via its [instance].
 *
 * @see SubPlugin
 * @author 321Productions
 */
interface ServerSubPlugin : SubPlugin {

    companion object {
        /**
         * The singleton instance of the [ServerSubPlugin].
         *
         * Its implementation is found in the plugin itself.
         *
         * @author 321Productions
         */
        @JvmStatic
        lateinit var instance: ServerSubPlugin
    }
}