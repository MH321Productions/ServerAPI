package de._321productions.pixelgames.api

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.module.AbstractModule
import de._321productions.pixelgames.module.Module
import de._321productions.pixelgames.module.ModuleType
import de._321productions.pixelgames.module.config.ConfigModuleImpl
import de._321productions.pixelgames.module.friend.FriendModuleImpl
import de._321productions.pixelgames.module.log.LogModuleImpl
import de._321productions.pixelgames.module.nick.NickModuleImpl
import de._321productions.pixelgames.module.realtime.RealtimeModuleImpl
import de._321productions.pixelgames.module.report.ReportModuleImpl
import de._321productions.pixelgames.util.collection.CounterSet
import de._321productions.pixelgames.util.permissions.PermissionHandlerImpl
import org.bukkit.entity.Player
import org.bukkit.plugin.ServicePriority

/**
 * Intern: Die Implementierung der [ServerAPI]
 * @author 321Productions
 */
class ApiImpl(private val plugin: Main) : ServerAPI {

    override val loadedModules = mutableListOf<AbstractModule>()
    val loadedSubs = CounterSet<SubPlugin>()

    private val nickModule: NickModuleImpl

    init {
        //API als RegisteredServiceProvider registrieren
        plugin.server.servicesManager.register(
            ServerAPI::class.java, this,
            plugin, ServicePriority.Normal
        )
        plugin.logger.info("API gestartet und betriebsbereit")

        //TODO: Module starten
        addModule(LogModuleImpl(plugin, this))
        addModule(ConfigModuleImpl(plugin, this))
        addModule(ReportModuleImpl(plugin, this))
//        addModule(ChatModule(plugin, this))
        addModule(RealtimeModuleImpl(plugin, this))
//        addModule(NPCModule(plugin, this))
        nickModule = addModule(NickModuleImpl(plugin, this))
        addModule(FriendModuleImpl(plugin, this))
//        addModule(PartyModule(plugin, this))
    }

    private fun <T: AbstractModule> addModule(module: T): T {
        if (module.init()) loadedModules.add(module)
        return module
    }

    fun stop() {
        plugin.logger.info("Stoppe API")


        //Die Module werden in umgekehrter Reihenfolge entladen (das Logging-Modul zuletzt)
        loadedModules.reverse()
        for (mod in loadedModules) mod.stop()


        //API als RegisteredServiceProvider stoppen
        plugin.server.servicesManager.unregister(ServerAPI::class.java, this)
        plugin.logger.info("API gestoppt")
    }

    override fun isModuleLoaded(type: ModuleType<*>): Boolean {
        for (m in loadedModules) {
            if (m.type == type && m.initialized) return true
        }

        return false
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : Module> getModule(type: ModuleType<T>): T {
        val module = loadedModules.find { it.type == type && it.initialized }
        if (module != null) return module as T
        else throw IllegalStateException("The module $type is not ready")
    }

    fun addSub(s: SubPlugin) {
        loadedSubs.add(s)
    }

    fun removeSub(s: SubPlugin) {
        loadedSubs.remove(s)
    }

    fun getControllingPlugin(player: Player): SubPlugin? {
        for (sub in loadedSubs) if (sub.isPlayerInGame(player)) {
            return sub
        }

        return null
    }

    override val permissionHandler: PermissionHandlerImpl
        get() = plugin.perms

    override fun isPlayerNicked(player: Player) = nickModule.isPlayerNicked(player)

    override fun getNickname(player: Player) = nickModule.getNickname(player)
}
