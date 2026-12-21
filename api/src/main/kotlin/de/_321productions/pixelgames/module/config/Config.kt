package de._321productions.pixelgames.module.config

import de._321productions.pixelgames.api.SubPlugin
import io.github.mh321productions.serverapi.module.config.server.ServerConfig

/**
 * A player config/stats containing the entries of the registered sub-plugins
 *
 * @author 321Productions
 */
interface Config {

    /**
     * Queries the server-wide player config
     */
    val server: ServerConfig

    fun hasEntry(subPlugin: SubPlugin): Boolean
    fun getEntry(subPlugin: SubPlugin): Any
    fun setEntry(subPlugin: SubPlugin, entry: Any)
    fun removeEntry(subPlugin: SubPlugin)
}