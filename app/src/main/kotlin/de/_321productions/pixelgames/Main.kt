package de._321productions.pixelgames

import com.comphenix.protocol.ProtocolLibrary
import com.comphenix.protocol.ProtocolManager
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.ServerSubPlugin
import io.github.mh321productions.serverapi.command.PixelExecutor
import io.github.mh321productions.serverapi.util.config.PluginConfig
import io.github.mh321productions.serverapi.util.io.PixelFilesystem
import io.github.mh321productions.serverapi.util.logging.PixelLogManager
import de._321productions.pixelgames.util.permissions.PermissionHandlerImpl
import org.bukkit.plugin.java.JavaPlugin

class Main : JavaPlugin() {
	lateinit var filesystem: PixelFilesystem
    private lateinit var logManager: PixelLogManager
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
        logManager = PixelLogManager(this)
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
