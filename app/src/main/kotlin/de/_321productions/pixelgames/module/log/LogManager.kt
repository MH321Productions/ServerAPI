package de._321productions.pixelgames.module.log

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.util.logging.LogHandler
import java.io.File
import java.io.IOException
import java.util.logging.Level
import java.util.logging.Logger

/**
 * This class adds/removes the [LogHandler] to the logger of the [SubPlugin]
 *
 * @param plugin The internal main class
 * @param sub The [SubPlugin] to register
 * @author 321Productions
 */
class LogManager(plugin: Main, val sub: SubPlugin) {

    val log: Logger = sub.logger
    val handler: LogHandler
    private val logFile: File = plugin.filesystem.getLogFile(sub)

    init {
        log.info("Starte API Logger")

        handler = try {
            val handler = LogHandler(logFile)
            log.addHandler(handler)
            log.info("API Logger gestartet")
            handler
        } catch (e: IOException) {
            log.log(Level.SEVERE, "Der API Logger konnte nicht gestartet werden:", e)
            throw e
        }
    }

    fun stop() {
        log.info("Stoppe API Logger")

        handler.close()
        log.removeHandler(handler)

        log.info("API Logger gestoppt")
    }
}
