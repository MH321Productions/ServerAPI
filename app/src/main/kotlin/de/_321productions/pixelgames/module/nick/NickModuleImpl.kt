package de._321productions.pixelgames.module.nick

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.module.AbstractModule
import de._321productions.pixelgames.module.ModuleType
import de._321productions.pixelgames.module.nick.command.NickCommand
import de._321productions.pixelgames.module.nick.command.UnNickCommand
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player

class NickModuleImpl(main: Main, api: ApiImpl) : AbstractModule(ModuleType.Nick, main, api), NickModule {

    private val nickedPlayers = mutableMapOf<Player, Component>()

    override fun initIntern() : Boolean {
        main.registerCommand(NickCommand(this))
        main.registerCommand(UnNickCommand(this))

        return true
    }

    override fun stopIntern() {
        nickedPlayers.forEach { [player, _] -> player.displayName(null) }
        nickedPlayers.clear()
    }

    override fun registerSubPlugin(sub: SubPlugin, func: () -> Unit) = registerIntern(sub, func)
    override fun unregisterSubPlugin(sub: SubPlugin) = unregisterIntern(sub)

    override fun isPlayerNicked(player: Player) = nickedPlayers.contains(player)
    override fun getNickname(player: Player) = nickedPlayers[player] ?: Component.text(player.name)

    override fun addNick(player: Player, nickname: Component) {
        nickedPlayers[player] = nickname
        player.displayName(nickname)
    }

    override fun removeNick(player: Player) {
        if (nickedPlayers.contains(player)) {
            player.displayName(null)
            nickedPlayers.remove(player)
        }
    }
}