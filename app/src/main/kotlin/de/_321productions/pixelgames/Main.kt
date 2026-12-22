package de._321productions.pixelgames

import com.comphenix.protocol.ProtocolLibrary
import com.comphenix.protocol.ProtocolManager
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.ServerSubPlugin
import de._321productions.pixelgames.module.log.LogManager
import de._321productions.pixelgames.util.config.PluginConfig
import de._321productions.pixelgames.util.io.PixelFilesystem
import de._321productions.pixelgames.util.permissions.PermissionHandlerImpl
import io.github.mh321productions.serverapi.command.PixelExecutor
import org.bukkit.plugin.java.JavaPlugin

class Main : JavaPlugin() {
	lateinit var filesystem: PixelFilesystem
    private lateinit var logManager: LogManager
	lateinit var api: ApiImpl
	lateinit var cmd: PixelExecutor<Main>
	lateinit var perms: PermissionHandlerImpl
    lateinit var protocol: ProtocolManager
    lateinit var conf: PluginConfig

    override fun onEnable() {
        logger.info("Starte Plugin")

        saveDefaultConfig()

        protocol = ProtocolLibrary.getProtocolManager()

        //Utility-Klassen starten
        ServerSubPlugin.init(this)
        conf = PluginConfig(config)
        filesystem = PixelFilesystem(this)
        logManager = LogManager(this, ServerSubPlugin.instance)
        cmd = PixelExecutor(this)
        perms = PermissionHandlerImpl(this)

        //API starten
        api = ApiImpl(this)

        //Testing
        /*cmd.registerCommand("pack", ResourcePackTest(this, api))
        cmd.registerCommand("node", NodeTest(this, api))*/
    }

    override fun onDisable() {
        //API stoppen
        api.stop()

        logger.info("Stoppe Plugin")

        logManager.stop()

        logger.info("Plugin gestoppt")
    }
}
