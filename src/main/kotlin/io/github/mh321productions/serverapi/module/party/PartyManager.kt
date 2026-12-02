package io.github.mh321productions.serverapi.module.party

import io.github.mh321productions.serverapi.Main
import io.github.mh321productions.serverapi.module.party.events.PartyRequestJoinEvent
import io.github.mh321productions.serverapi.module.party.events.PlayerRequestJoinEvent
import io.github.mh321productions.serverapi.util.functional.KotlinBukkitRunnable
import io.github.mh321productions.serverapi.util.message.MessageBuilder
import io.github.mh321productions.serverapi.util.message.MessageFormatter
import io.github.mh321productions.serverapi.util.message.MessagePrefix
import io.github.mh321productions.serverapi.util.trigger.TriggerEvent
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.scheduler.BukkitTask

class PartyManager(private val module: PartyModule, private val main: Main) : Listener {

    private val parties = mutableSetOf<Party>()
    private val players = mutableMapOf<Player, Party>()

    /**
     * - Key: Invited player
     * - Value: Map (inviter to timeout)
     */
    private val invitations = mutableMapOf<Player, MutableMap<Player, BukkitTask>>()

    init {
        main.server.pluginManager.registerEvents(this, main)
    }

    fun isPlayerInParty(player: Player) = players.contains(player)
    fun getParty(player: Player): Party? = players[player]
    fun getInvitationsFor(player: Player): Set<Player> = invitations[player]?.keys ?: emptySet()

    fun addInvitation(inviter: Player, invitedPlayer: Player): InvitationCreationResult {
        if (invitations[invitedPlayer]?.contains(inviter) == true) return InvitationCreationResult.AlreadyInvited
        else if (isPlayerInParty(invitedPlayer)) return InvitationCreationResult.AlreadyInParty

        val timeout = KotlinBukkitRunnable {
            invitations[invitedPlayer]?.remove(inviter)
        }.runTaskLater(main, main.conf.modules.party.inviteTimeoutSeconds * 20L)

        if (invitations[invitedPlayer] != null) invitations[invitedPlayer]?.set(inviter, timeout)
        else invitations[invitedPlayer] = mutableMapOf(inviter to timeout)

        return InvitationCreationResult.Created
    }

    fun acceptInvitation(inviter: Player, invitedPlayer: Player): Boolean {
        val task = invitations[invitedPlayer]?.remove(inviter) ?: return false
        task.cancel()

        val party = getParty(inviter) ?: createParty(inviter)
        if (party.addPlayer(invitedPlayer)) {
            players[invitedPlayer] = party
            return true
        }

        return false
    }

    fun denyInvitation(inviter: Player, invitedPlayer: Player): Boolean {
        val task = invitations[invitedPlayer]?.remove(inviter)
        task?.cancel()
        return task != null
    }

    fun kickPlayer(leader: Player, playerToKick: Player): Boolean {
        val party = getParty(leader) ?: return false
        if (!party.isLeader(leader)) return false

        val res = party.removePlayer(playerToKick)
        if (res) players.remove(playerToKick)

        return res
    }

    fun promotePlayer(leader: Player, playerToPromote: Player): Boolean {
        val party = getParty(leader) ?: return false
        if (!party.isLeader(leader)) return false

        party.setLeader(playerToPromote)

        return true
    }

    private fun createParty(leader: Player): Party {
        val party = Party(leader, main)
        parties += party

        players[leader] = party

        return party
    }

    fun removeParty(party: Party) {
        parties -= party
        party.players.forEach { players.remove(it) }
    }

    @EventHandler
    fun onTrigger(event: TriggerEvent) {
        if (!module.triggers.contains(event.trigger)) return

        val party = getParty(event.player)

        val request =
            if (party != null && party.isLeader(event.player)) PartyRequestJoinEvent(party, event.trigger)
            else PlayerRequestJoinEvent(event.player, event.trigger)

        main.server.pluginManager.callEvent(event)

        //TODO: Remake message
        if (request.ktCancelled) {
            val builder = MessageBuilder()
                .setPrefixes(MessagePrefix.Server)
                .addComponent("Du konntest nicht beitreten")

            if (request.customDenyMessage != null) builder.addComponent(": ").addComponent(request.customDenyMessage!!)

            MessageFormatter.sendMessage(event.player, builder.build())
        }
    }
}