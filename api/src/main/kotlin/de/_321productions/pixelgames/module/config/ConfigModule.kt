package de._321productions.pixelgames.module.config

import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.module.Module
import java.util.UUID

/**
 * This module centralizes the I/O of player configs and stats.
 *
 * Sub-plugins may register their own config and/or stat classes (although they don't have to).
 * To use their own config/stats, sub-plugins have to:
 *
 * 1. Create their own [ConfigInfo] and pass it via the [SubPlugin.configInfo] property
 * 2. Register themselves with this module (see [Module.registerSubPlugin])
 * 3. Query the config/stats of a player
 * 4. Retrieve its entry in the config/stats via [Config.getEntry] and cast it to its own class
 * 5. Edit the config/stat values and save the new entry in the config via [Config.setEntry]
 *
 * @author 321Productions
 */
interface ConfigModule : Module {

    /**
     * Queries the config of a player, loading it if necessary
     *
     * @param uuid The UUID of the player
     * @return The loaded config
     */
    fun getPlayerConfig(uuid: UUID): Config

    /**
     * Queries the stats of a player, loading them if necessary
     *
     * @param uuid The UUID of the player
     * @return The loaded stats
     */
    fun getPlayerStats(uuid: UUID): Config

    /**
     * Queries whether the config of a player is loaded
     *
     * @param uuid The UUID of the player
     * @return Whether the config is loaded
     */
    fun isPlayerConfigLoaded(uuid: UUID): Boolean

    /**
     * Queries whether the stats of a player are loaded
     *
     * @param uuid The UUID of the player
     * @return Whether the stats are loaded
     */
    fun arePlayerStatsLoaded(uuid: UUID): Boolean
}