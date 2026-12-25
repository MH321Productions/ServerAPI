package de._321productions.pixelgames

import com.comphenix.protocol.ProtocolLibrary
import com.comphenix.protocol.ProtocolManager
import com.mojang.brigadier.tree.LiteralCommandNode
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.ServerSubPlugin
import de._321productions.pixelgames.command.CommandProvider
import de._321productions.pixelgames.module.log.LogManager
import de._321productions.pixelgames.util.config.PluginConfig
import de._321productions.pixelgames.util.io.PixelFilesystem
import de._321productions.pixelgames.util.permissions.PermissionHandlerImpl
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import org.bukkit.plugin.java.JavaPlugin

class Main : JavaPlugin() {
	lateinit var filesystem: PixelFilesystem
    private lateinit var logManager: LogManager
	lateinit var api: ApiImpl
	lateinit var perms: PermissionHandlerImpl
    lateinit var protocol: ProtocolManager
    lateinit var conf: PluginConfig

    private val cmd = mutableListOf<CommandProvider>()

    override fun onEnable() {
        logger.info("Starte Plugin")

        saveDefaultConfig()

        protocol = ProtocolLibrary.getProtocolManager()

        //Utility-Klassen starten
        ServerSubPlugin.init(this)
        conf = PluginConfig(config)
        filesystem = PixelFilesystem(this)
        logManager = LogManager(this, ServerSubPlugin.instance)
        perms = PermissionHandlerImpl(this)

        //API starten
        api = ApiImpl(this)

        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            cmd.forEach { event.registrar().register(it.command, it.description, it.aliases) }
        }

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

    fun registerCommand(command: CommandProvider) = cmd.add(command)
}
