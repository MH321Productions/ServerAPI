package io.github.mh321productions.serverapi.module.party

import io.github.mh321productions.serverapi.Main
import org.bukkit.entity.Player

class Party(leader: Player, private val main: Main) {

    private val maxMembers: Int get() = main.conf.modules.party.maxMembers
    var leader = leader
        internal set

    val players: Set<Player>
        field = mutableSetOf(leader)

    val size: Int get() = players.size
    val isFull: Boolean get() = players.size >= maxMembers
    val isActive: Boolean get() = players.isNotEmpty()

    internal fun addPlayer(player: Player): Boolean {
        if (isFull) return false
        return players.add(player)
    }

    internal fun removePlayer(player: Player) = players.remove(player)

    fun hasPlayer(player: Player) = players.contains(player)
    fun isLeader(player: Player) = leader == player
}