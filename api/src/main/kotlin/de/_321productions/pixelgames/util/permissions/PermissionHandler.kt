package de._321productions.pixelgames.util.permissions

import net.luckperms.api.model.user.User
import net.luckperms.api.node.NodeType
import net.luckperms.api.node.types.InheritanceNode
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.util.*

/**
 * A util class interacting directly with LuckPerms
 * to make ranks, rank permissions and permissions
 * more accessible than via Vault.
 * @author 321Productions
 */
interface PermissionHandler {

    fun getUser(player: Player): User
    suspend fun getOfflineUserAsync(uuid: UUID): User

    /**
     * Fragt ab, ob ein Spieler eine Permission hat
     * @param user Die LuckPerms-Instanz des Spielers
     * @param perm Die Permission
     * @return Ob die Permission vorhanden und aktiviert ist
     */
    fun hasPermission(user: User, perm: String): Boolean

    /**
     * Fragt ab, ob ein Spieler eine Permission hat
     * @param p Der Spieler
     * @param perm Die Permission
     * @return Ob die Permission vorhanden und aktiviert ist
     */
    fun hasPermission(p: Player, perm: String): Boolean

    /**
     * Fragt ab, ob ein Spieler eine Permission hat
     * @param uuid Die UUID des Spielers
     * @param perm Die Permission
     * @return Ob die Permission vorhanden und aktiviert ist
     */
    suspend fun hasPermissionAsync(uuid: UUID, perm: String): Boolean

    /**
     * Fragt ab, ob ein Spieler einen Rang hat (beinhaltet vererbte Gruppen)
     * @param u Die LuckPerms-Instanz des Spielers
     * @param rank Der interne Name des Rangs
     * @return Ob der Rang zugewiesen ist
     */
    fun hasRank(u: User, rank: String): Boolean

    /**
     * Fragt ab, ob ein Spieler einen Rang hat (beinhaltet vererbte Gruppen)
     * @param u Die LuckPerms-Instanz des Spielers
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    fun hasRank(u: User, rank: Rank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen Rang hat (beinhaltet vererbte Gruppen)
     * @param p Der Spieler
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    fun hasRank(p: Player, rank: Rank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen Rang hat (beinhaltet vererbte Gruppen)
     * @param uuid Die UUID des Spielers
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    suspend fun hasRankAsync(uuid: UUID, rank: Rank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen Rang hat (beinhaltet vererbte Gruppen)
     * @param p Der Spieler
     * @param rank Der interne Name des Rangs
     * @return Ob der Rang zugewiesen ist
     */
    fun hasRank(p: Player, rank: String): Boolean

    /**
     * Fragt ab, ob ein Spieler einen Rang hat (beinhaltet vererbte Gruppen)
     * @param uuid Die UUID des Spielers
     * @param rank Der interne Name des Rangs
     * @return Ob der Rang zugewiesen ist
     */
    suspend fun hasRankAsync(uuid: UUID, rank: String): Boolean

    /**
     * Fragt ab, ob ein Spieler einen Rang hat (beinhaltet vererbte Gruppen)
     * @param p Der Spieler
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    fun hasRank(p: Player, rank: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen Rang hat (beinhaltet vererbte Gruppen)
     * @param uuid Die UUID des Spielers
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    suspend fun hasRankAsync(uuid: UUID, rank: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen Rang hat (beinhaltet vererbte Gruppen)
     * @param u Die LuckPerms-Instanz des Spielers
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    fun hasRank(u: User, rank: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler mindestens einen der gegebenen Ränge hat (beinhaltet vererbte Gruppen)
     * @param p Der Spieler
     * @param ranks Die Ränge
     * @return Ob der Rang zugewiesen ist
     */
    fun hasRank(p: Player, vararg ranks: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler mindestens einen der gegebenen Ränge hat (beinhaltet vererbte Gruppen)
     * @param uuid Die UUID des Spielers
     * @param ranks Die Ränge
     * @return Ob der Rang zugewiesen ist
     */
    suspend fun hasRankAsync(uuid: UUID, vararg ranks: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler mindestens einen der gegebenen Ränge hat (beinhaltet vererbte Gruppen)
     * @param u Die LuckPerms-Instanz des Spielers
     * @param ranks Die Ränge
     * @return Ob der Rang zugewiesen ist
     */
    fun hasRank(u: User, vararg ranks: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen expliziten Rang hat (ohne vererbte Gruppen)
     * @param p Der Spieler
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    fun hasExplicitRank(p: Player, rank: Rank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen expliziten Rang hat (ohne vererbte Gruppen)
     * @param uuid Die UUID des Spielers
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    suspend fun hasExplicitRankAsync(uuid: UUID, rank: Rank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen expliziten Rang hat (ohne vererbte Gruppen)
     * @param u Die LuckPerms-Instanz des Spielers
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    fun hasExplicitRank(u: User, rank: Rank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen expliziten Rang hat (ohne vererbte Gruppen)
     * @param p Der Spieler
     * @param rank Der interne Name des Rangs
     * @return Ob der Rang zugewiesen ist
     */
    fun hasExplicitRank(p: Player, rank: String): Boolean

    /**
     * Fragt ab, ob ein Spieler einen expliziten Rang hat (ohne vererbte Gruppen)
     * @param uuid Die UUID des Spielers
     * @param rank Der interne Name des Rangs
     * @return Ob der Rang zugewiesen ist
     */
    suspend fun hasExplicitRankAsync(uuid: UUID, rank: String): Boolean

    /**
     * Fragt ab, ob ein Spieler einen expliziten Rang hat (ohne vererbte Gruppen)
     * @param u Die LuckPerms-Instanz des Spielers
     * @param rank Der interne Name des Rangs
     * @return Ob der Rang zugewiesen ist
     */
    fun hasExplicitRank(u: User, rank: String): Boolean

    /**
     * Fragt ab, ob ein Spieler einen expliziten Rang hat (ohne vererbte Gruppen)
     * @param p Der Spieler
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    fun hasExplicitRank(p: Player, rank: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen expliziten Rang hat (ohne vererbte Gruppen)
     * @param uuid Die UUID des Spielers
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    suspend fun hasExplicitRankAsync(uuid: UUID, rank: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler einen expliziten Rang hat (ohne vererbte Gruppen)
     * @param u Die LuckPerms-Instanz des Spielers
     * @param rank Der Rang
     * @return Ob der Rang zugewiesen ist
     */
    fun hasExplicitRank(u: User, rank: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler mindestens einen der gegebenen expliziten Ränge hat (ohne vererbte Gruppen)
     * @param p Der Spieler
     * @param ranks Die Ränge
     * @return Ob der Rang zugewiesen ist
     */
    fun hasExplicitRank(p: Player, vararg ranks: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler mindestens einen der gegebenen expliziten Ränge hat (ohne vererbte Gruppen)
     * @param uuid Die UUID des Spielers
     * @param ranks Die Ränge
     * @return Ob der Rang zugewiesen ist
     */
    suspend fun hasExplicitRankAsync(uuid: UUID, vararg ranks: DefaultRank): Boolean

    /**
     * Fragt ab, ob ein Spieler mindestens einen der gegebenen expliziten Ränge hat (ohne vererbte Gruppen)
     * @param u Die LuckPerms-Instanz des Spielers
     * @param ranks Die Ränge
     * @return Ob der Rang zugewiesen ist
     */
    fun hasExplicitRank(u: User, vararg ranks: DefaultRank): Boolean

    /**
     * Fragt einen Rang nach dem internen Namen ab
     * @param internalName Der interne Name des Rangs
     * @return Der Rang oder `null`
     */
    fun getRank(internalName: String): Rank?

    /**
     * Fragt einen Rang nach der Permission Node ab
     * @param node Die LuckPerms [InheritanceNode]
     * @return Der Rang oder `null`
     */
    fun getRank(node: InheritanceNode): Rank?

    /**
     * Fragt mehrere Ränge nach den Permission Nodes ab
     * @param nodes Die LuckPerms [InheritanceNode]
     * @return Eine Liste mit validen Rängen oder eine leere Liste
     */
    fun getRanks(nodes: Collection<InheritanceNode>): List<Rank>

    /**
     * Fragt mehrere Ränge nach den internen Namen ab
     * @param internalNames Die LuckPerms [InheritanceNode]
     * @return Eine Liste mit validen Rängen oder eine leere Liste
     */
    fun getRanks(internalNames: List<String>): List<Rank>

    /**
     * Gibt alle Ränge eines Spielers zurück
     * @param user Die LuckPerms-Instanz des Spielers
     * @return Die Liste der Ränge oder eine leere Liste
     */
    fun getRanks(user: User): List<Rank>

    /**
     * Gibt alle Ränge eines Spielers zurück
     * @param player Der Spieler
     * @return Die Liste der Ränge oder eine leere Liste
     */
    fun getRanks(player: Player): List<Rank>

    /**
     * Gibt alle Ränge eines Spielers zurück
     * @param uuid Die UUID des Spielers
     * @return Die Liste der Ränge oder eine leere Liste
     */
    suspend fun getRanksAsync(uuid: UUID): List<Rank>

    /**
     * Gibt den höchsten Rang eines Spielers zurück
     * @param u Die LuckPerms-Instanz des Spielers
     * @return Der höchste Rang oder default
     */
    fun getHighestRank(u: User): Rank

    /**
     * Gibt den höchsten Rang eines Spielers zurück
     * @param p Der Spieler
     * @return Der höchste Rang oder default
     */
    fun getHighestRank(p: Player): Rank

    /**
     * Gibt den höchsten Rang eines Spielers zurück
     * @param uuid Die UUID des Spielers
     * @return Der höchste Rang oder default
     */
    suspend fun getHighestRankAsync(uuid: UUID): Rank

    /**
     * Gibt den default (Spieler) Rank zurück
     * @return Der Rang
     */
    val defaultRank: Rank
}