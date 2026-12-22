package de._321productions.pixelgames.module.log

import de._321productions.pixelgames.module.Module
import org.bukkit.plugin.Plugin

/**
 * The logging module creates a separate log file for every registered sub-plugin,
 * which gets written via the internal logger.
 *
 * To use this module, simply call the [registerSubPlugin] method.
 * If the module gets stopped or the sub-plugin unregisters, the log file gets closed.
 *
 * The log file is saved under `plugins/ServerAPI/logs/<sub-plugin name>.log`
 *
 * @see Plugin.getLogger
 * @author 321Productions
 */
interface LogModule : Module