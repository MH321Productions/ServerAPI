package de._321productions.pixelgames.module.config

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.ServerSubPluginImpl
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.api.server.ServerSubPlugin
import de._321productions.pixelgames.module.AbstractModule
import de._321productions.pixelgames.module.ModuleType
import de._321productions.pixelgames.module.friend.FriendModule
import de._321productions.pixelgames.util.formatting.StringFormatter
import de._321productions.pixelgames.util.functional.KotlinBukkitRunnable
import net.kyori.adventure.text.Component.newline
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.event.HoverEvent
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.scheduler.BukkitTask
import java.util.*

class ConfigModuleImpl(main: Main, api: ApiImpl) : AbstractModule(ModuleType.Config, main, api), ConfigModule, Listener {

    lateinit var files : ConfigFilesystem

    private val configs = mutableMapOf<UUID, PlayerConfig>()
    private val stats = mutableMapOf<UUID, PlayerStats>()
    private val autoSaveTasks = mutableMapOf<UUID, BukkitTask>()
    internal val pluginConfigClasses = mutableMapOf<SubPlugin, ConfigInfo>()

    override fun initIntern(): Boolean {
        main.server.pluginManager.registerEvents(this, main)

        pluginConfigClasses[ServerSubPlugin.instance] = ServerSubPlugin.instance.configInfo

        log.info("Initializing config directories")
        files = ConfigFilesystem(main, this)
        return files.init()
    }

    override fun stopIntern() {
        log.info("Unloading ${configs.size} configs and ${stats.size} stats")
        autoSaveTasks.forEach { [_, v] -> v.cancel() }
        configs.forEach { [_, v] -> v.saveToFile() }
        stats.forEach { [_, v] -> v.saveToFile() }

        autoSaveTasks.clear()
        configs.clear()
        stats.clear()
    }

    override fun registerSubPlugin(sub: SubPlugin, func: () -> Unit): Boolean {
        pluginConfigClasses[sub] = sub.configInfo

        return registerIntern(sub, func)
    }

    override fun unregisterSubPlugin(sub: SubPlugin) {
        pluginConfigClasses.remove(sub)
        unregisterIntern(sub)
    }

    override fun getPlayerConfig(uuid: UUID) = configs[uuid] ?: run {
        loadPlayerConfig(uuid)
        configs[uuid]!!
    }

    override fun getPlayerStats(uuid: UUID) = stats[uuid] ?: run {
        loadPlayerStats(uuid)
        stats[uuid]!!
    }

    override fun isPlayerConfigLoaded(uuid: UUID) = configs.containsKey(uuid)
    override fun arePlayerStatsLoaded(uuid: UUID) = stats.containsKey(uuid)

    private fun loadPlayerConfig(uuid: UUID, checkOnlineStatus: Boolean = true) : Boolean {
        if (configs.containsKey(uuid)) return configs[uuid]!!.loadFromFile()
        if (checkOnlineStatus && !isPlayerOnline(uuid)) KotlinBukkitRunnable {unloadPlayerConfig(uuid)}.runTaskLater(main, 20 * 60 * 10)

        val conf = PlayerConfig(main, this, uuid)
        configs[uuid] = conf
        val res = conf.loadFromFile()
        return res
    }

    private fun loadPlayerStats(uuid: UUID, checkOnlineStatus: Boolean = true) : Boolean {
        if (stats.containsKey(uuid)) return stats[uuid]!!.loadFromFile()
        if (checkOnlineStatus && !isPlayerOnline(uuid)) KotlinBukkitRunnable {unloadPlayerStats(uuid)}.runTaskLater(main, 20 * 60 * 10)

        val conf = PlayerStats(main, this, uuid)
        stats[uuid] = conf
        return conf.loadFromFile()
    }

    private fun unloadPlayerConfig(uuid: UUID, save: Boolean = true) : Boolean {
        val entry = configs.remove(uuid)
        return if (save && entry != null) entry.saveToFile() else true
    }

    private fun unloadPlayerStats(uuid: UUID, save: Boolean = true) : Boolean {
        val entry = stats.remove(uuid)
        return if (save && entry != null) entry.saveToFile() else true
    }

    private fun isPlayerOnline(uuid: UUID) = main
        .server
        .onlinePlayers
        .any { it.uniqueId == uuid }

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        log.info("Loading stats and configs from player ${event.player.name}")

        val player = event.player
        val uuid = player.uniqueId
        loadPlayerConfig(uuid, false)
        loadPlayerStats(uuid, false)

        //Messages to online friends
        val friendJoinMsg = text()
            .append(FriendModule.msgPrefix)
            .append(StringFormatter.formatPlayerName(player, main.perms.getHighestRank(player)))
            .append(text(" ist nun ", NamedTextColor.GRAY))
            .append(text("online", NamedTextColor.GREEN))
            .build()

        getPlayerConfig(event.player.uniqueId)
            .server.friends.friends
            .mapNotNull { main.server.getPlayer(it) }
            .forEach { it.sendMessage(friendJoinMsg) }

        //Messages to joining player
        val numberOfIncomingRequests = getPlayerConfig(uuid).server.friends.incomingRequests.size
        if (numberOfIncomingRequests > 0) {
            val incomingRequestsMsg = text()
                .append(FriendModule.msgPrefix)
                .append(text("Du hast ", NamedTextColor.GRAY))
                .append(text(numberOfIncomingRequests, NamedTextColor.YELLOW))
                .append(text(" offene Freundschaftsanfrage${if (numberOfIncomingRequests == 1) "" else "n"}", NamedTextColor.GRAY))
                .build()

            player.sendMessage(incomingRequestsMsg)
        }

        val onlineFriends = getPlayerConfig(uuid)
            .server.friends.friends
            .mapNotNull { main.server.getPlayer(it) }
        if (onlineFriends.isNotEmpty()) {
            val onlineFriendsMsg = text()
                .append(FriendModule.msgPrefix)
                .append(text("Aktuell ${if (onlineFriends.size == 1) "ist" else "sind"} ", NamedTextColor.GRAY))
                .append(text(onlineFriends.size, NamedTextColor.YELLOW)
                    .hoverEvent(HoverEvent.showText(onlineFriends
                        .map { StringFormatter.formatPlayerName(it, main.perms.getHighestRank(it)) }
                        .reduce { a, b -> a.append(newline()).append(b) }
                    ))
                )
                .append(text(" deiner Freunde online", NamedTextColor.GRAY))
                .build()

            player.sendMessage(onlineFriendsMsg)
        }


        //Auto Save
        autoSaveTasks[event.player.uniqueId] = KotlinBukkitRunnable {
            log.info("Auto-saving configs and stats of player ${event.player.name}")

            configs[event.player.uniqueId]?.saveToFile()
            stats[event.player.uniqueId]?.saveToFile()
        }.runTaskTimer(main, 20 * 60 * 60, 20 * 60 * 60)
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        log.info("Unloading stats and configs from player ${event.player.name}")

        val player = event.player
        val uuid = player.uniqueId
        val friendLeaveMsg = text()
            .append(FriendModule.msgPrefix)
            .append(StringFormatter.formatPlayerName(player, main.perms.getHighestRank(player)))
            .append(text(" ist nun ", NamedTextColor.GRAY))
            .append(text("offline", NamedTextColor.RED))
            .build()

            getPlayerConfig(event.player.uniqueId)
                .server.friends.friends
                .mapNotNull { main.server.getPlayer(it) }
                .forEach { it.sendMessage(friendLeaveMsg) }

        unloadPlayerConfig(uuid)
        unloadPlayerStats(uuid)

        autoSaveTasks.remove(event.player.uniqueId)?.cancel()
    }
}