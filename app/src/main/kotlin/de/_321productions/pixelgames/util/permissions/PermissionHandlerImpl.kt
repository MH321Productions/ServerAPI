package de._321productions.pixelgames.util.permissions

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.util.functional.KotlinBukkitRunnable
import kotlinx.coroutines.future.await
import net.luckperms.api.LuckPerms
import net.luckperms.api.LuckPermsProvider
import net.luckperms.api.model.user.User
import net.luckperms.api.node.NodeType
import net.luckperms.api.node.types.InheritanceNode
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.server.ServerLoadEvent
import java.util.*
import java.util.logging.Level

class PermissionHandlerImpl(private val main: Main): PermissionHandler, Listener {
    private val lp: LuckPerms
    private val log = main.logger
    private var isLoaded = false
    val ranks: List<RankImpl>

    init {
        val provider = main.server.servicesManager.getRegistration(LuckPerms::class.java)
        lp = if (provider != null) provider.provider
        else {
            log.warning("LuckPerms Provider nicht gefunden. Versuche Singleton")
            try {
                LuckPermsProvider.get()
            } catch (ex: IllegalStateException) {
                log.log(Level.SEVERE, "Konnte nicht mit LuckPerms verbinden:", ex)
                throw ex
            }
        }

        //Ränge laden
        ranks = lp.groupManager.loadedGroups
            .map { RankImpl(main, it, lp) }
            .sortedWith(Comparator(Rank::sortByWeight))

        log.info("${ranks.size} Ränge geladen:")
        for (r in ranks) log.info(r.toDisplayString())

        main.server.pluginManager.registerEvents(this, main)
        LuckPermsListener(main, this, lp).registerEvents()
    }

    fun Player.lpUser(): User = lp.getPlayerAdapter(Player::class.java).getUser(this)
    suspend fun UUID.lpOfflineUser(): User = lp.userManager.loadUser(this).await()

    override fun getUser(player: Player) = lp.getPlayerAdapter(Player::class.java).getUser(player)
    override suspend fun getOfflineUserAsync(uuid: UUID): User = lp.userManager.loadUser(uuid).await()

    override fun hasPermission(user: User, perm: String) = getRanks(user).firstOrNull { it.definesPermission(perm) }?.hasPermission(perm) ?: false
    override fun hasPermission(p: Player, perm: String) = hasPermission(p.lpUser(), perm)
    override suspend fun hasPermissionAsync(uuid: UUID, perm: String) = hasPermission(uuid.lpOfflineUser(), perm)

    override fun hasRank(u: User, rank: String) = getRanks(u)
        .flatMap { listOf(it.name, *it.subGroups.toTypedArray()) }
        .contains(rank)
    override fun hasRank(u: User, rank: Rank) = hasRank(u, rank.name)
    override fun hasRank(p: Player, rank: Rank) = hasRank(p.lpUser(), rank)
    override fun hasRank(p: Player, rank: String) = hasRank(p.lpUser(), rank)
    override fun hasRank(p: Player, rank: DefaultRank) = hasRank(p.lpUser(), rank.rankName)
    override fun hasRank(u: User, rank: DefaultRank) = hasRank(u, rank.rankName)
    override fun hasRank(p: Player, vararg ranks: DefaultRank) = ranks.any { hasRank(p, it) }
    override fun hasRank(u: User, vararg ranks: DefaultRank) = ranks.any { hasRank(u, it) }
    override suspend fun hasRankAsync(uuid: UUID, rank: Rank) = hasRank(uuid.lpOfflineUser(), rank.name)
    override suspend fun hasRankAsync(uuid: UUID, rank: String): Boolean = hasRank(uuid.lpOfflineUser(), rank)
    override suspend fun hasRankAsync(uuid: UUID, rank: DefaultRank) = hasRank(uuid.lpOfflineUser(), rank.rankName)
    override suspend fun hasRankAsync(uuid: UUID, vararg ranks: DefaultRank) = ranks.any { hasRankAsync(uuid, it) }

    override fun hasExplicitRank(p: Player, rank: Rank) = getRanks(p).contains(rank)
    override fun hasExplicitRank(u: User, rank: Rank) = getRanks(u).contains(rank)
    override fun hasExplicitRank(p: Player, rank: String) = hasExplicitRank(p.lpUser(), rank)
    override fun hasExplicitRank(u: User, rank: String) = getRanks(u).map { it.name }.contains(rank)
    override fun hasExplicitRank(p: Player, rank: DefaultRank) = hasExplicitRank(p, rank.rankName)
    override fun hasExplicitRank(u: User, rank: DefaultRank) = hasExplicitRank(u, rank.rankName)
    override fun hasExplicitRank(p: Player, vararg ranks: DefaultRank) = hasExplicitRank(p.lpUser(), *ranks)
    override fun hasExplicitRank(u: User, vararg ranks: DefaultRank) = ranks.any { hasExplicitRank(u, it) }
    override suspend fun hasExplicitRankAsync(uuid: UUID, rank: Rank) = getRanks(uuid.lpOfflineUser()).contains(rank)
    override suspend fun hasExplicitRankAsync(uuid: UUID, rank: String) = hasExplicitRank(uuid.lpOfflineUser(), rank)
    override suspend fun hasExplicitRankAsync(uuid: UUID, rank: DefaultRank) = hasExplicitRank(uuid.lpOfflineUser(), rank.rankName)
    override suspend fun hasExplicitRankAsync(uuid: UUID, vararg ranks: DefaultRank) = hasExplicitRank(uuid.lpOfflineUser(), *ranks)

    private fun searchRank(internalName: String) = ranks.indexOfFirst { it.name == internalName }

    override fun getRank(internalName: String): RankImpl? {
        val index = searchRank(internalName)

        return if (index != -1) ranks[index]
        else null
    }
    override fun getRank(node: InheritanceNode) = getRank(node.key.substring(6))
    override fun getRanks(nodes: Collection<InheritanceNode>) = nodes.mapNotNull { getRank(it) }
    override fun getRanks(internalNames: List<String>) = internalNames.mapNotNull { getRank(it) }
    override fun getRanks(user: User) = getRanks(user.getNodes(NodeType.INHERITANCE)).sortedWith(Comparator(Rank::sortByWeight))
    override fun getRanks(player: Player) = getRanks(player.lpUser())
    override suspend fun getRanksAsync(uuid: UUID) = getRanks(uuid.lpOfflineUser())

    override fun getHighestRank(u: User): RankImpl {
        val nodes = u.getNodes(NodeType.INHERITANCE)
        if (nodes.isEmpty()) return defaultRank //Fallback auf default


        val userRanks = getRanks(nodes).toMutableList()
        if (userRanks.isEmpty()) return defaultRank //Fallback auf default

        return userRanks.maxByOrNull { it.weight }!!
    }
    override fun getHighestRank(p: Player) = getHighestRank(p.lpUser())
    override suspend fun getHighestRankAsync(uuid: UUID) = getHighestRank(uuid.lpOfflineUser())

    override val defaultRank: RankImpl
        get() = ranks.last()

    /**
     * Intern: Lädt die Permissions, nachdem der Server gestartet ist,
     * damit alle Wildcards und Child-Permissions aufgelöst werden können
     * @author 321Productions
     */
    @EventHandler
    fun onLoad(event: ServerLoadEvent?) {
        KotlinBukkitRunnable {
            if (isLoaded) return@KotlinBukkitRunnable

            log.info("Lade Permissions")
            for (r in ranks) r.loadPermissions()
            isLoaded = true
            log.info("Permissions geladen")
        }.runTask(main)
    }
}
