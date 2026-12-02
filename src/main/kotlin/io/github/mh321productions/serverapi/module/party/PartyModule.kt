package io.github.mh321productions.serverapi.module.party

import io.github.mh321productions.serverapi.Main
import io.github.mh321productions.serverapi.api.APIImplementation
import io.github.mh321productions.serverapi.api.SubPlugin
import io.github.mh321productions.serverapi.module.Module
import io.github.mh321productions.serverapi.module.ModuleType
import io.github.mh321productions.serverapi.module.party.events.PartyRequestJoinEvent
import io.github.mh321productions.serverapi.module.party.events.PlayerRequestJoinEvent
import io.github.mh321productions.serverapi.util.trigger.Trigger
import org.bukkit.entity.Player

/**
 * The party module handles player partys, as well as helping them join into games. To achieve that, do the following:
 *
 * 1. Define [Trigger]s for starting your game (e.g. for clicking a sign to join a specific map)
 * 2. Make those available to the PartyModule via the [SubPlugin.startTriggers] list and **don't listen to them directly**
 * 3. The PartyModule sends a [PartyRequestJoinEvent] whenever a party leader wants to join or a
 * [PlayerRequestJoinEvent] whenever a single player (or a player inside a party who is not the party leader) wants to join
 * 4. When the player or party are not allowed to join, cancel the event and optionally provide a custom deny message
 */
class PartyModule(main: Main, api: APIImplementation) : Module(ModuleType.Party, main, api) {

    private val manager = PartyManager(this, main)
    internal val triggers: Set<Trigger>
        get() = loadedSubPlugins
            .map { it.key.startTriggers }
            .flatten()
            .toSet()

    override fun initIntern() = true
    override fun stopIntern() = Unit
    override fun registerSubPlugin(sub: SubPlugin, func: () -> Unit) = addIntern(sub, func)
    override fun unregisterSubPlugin(sub: SubPlugin) = removeIntern(sub)

    /**
     * Checks if a player is in a party
     */
    fun isPlayerInParty(player: Player) = manager.isPlayerInParty(player)

    /**
     * Returns the party the player is in or `null`
     */
    fun getParty(player: Player): Party? = manager.getParty(player)
}