package io.github.mh321productions.serverapi.module.party

import io.github.mh321productions.serverapi.Main
import org.bukkit.entity.Player

class Party(leader: Player, private val main: Main) {

    private val _players = mutableSetOf(leader)
    private var _leader = leader
    private val maxMembers: Int get() = main.conf.modules.party.maxMembers

    val players: Set<Player> get() = _players
    val leader: Player get() = _leader
    val size: Int get() = _players.size

    val isFull: Boolean get() = _players.size >= maxMembers
    val isActive: Boolean get() = players.isNotEmpty()

    internal fun addPlayer(player: Player): Boolean {
        if (isFull) return false
        return _players.add(player)
    }

    internal fun removePlayer(player: Player) = _players.remove(player)
    internal fun setLeader(leader: Player) {
        _leader = leader
    }

    fun hasPlayer(player: Player) = _players.contains(player)
    fun isLeader(player: Player) = _leader == player
}