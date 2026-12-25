package de._321productions.pixelgames.module.friend

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.module.AbstractModule
import de._321productions.pixelgames.module.ModuleType
import de._321productions.pixelgames.module.config.server.ServerFriendConfig
import de._321productions.pixelgames.module.friend.command.FriendCommand
import org.bukkit.entity.Player
import java.util.*

/**
 * A wrapper module for the [ServerFriendConfig] entry
 */
class FriendModuleImpl(main: Main, api: ApiImpl) : AbstractModule(ModuleType.Friend, main, api), FriendModule {

    private val conf = api.getModule(ModuleType.Config)

    override fun initIntern() : Boolean {
        main.registerCommand(FriendCommand(main, api, this))

        return true
    }

    override fun stopIntern() {}
    override fun registerSubPlugin(sub: SubPlugin, func: () -> Unit) = registerIntern(sub, func)
    override fun unregisterSubPlugin(sub: SubPlugin) = unregisterIntern(sub)

    override val maxNumberOfFriends : Int
        get() = main.conf.modules.friend.maxFriends

    override fun getFriends(player: UUID) = conf
        .getPlayerConfig(player)
        .server.friends.friends
        .toList()

    override fun getOutgoingRequests(player: UUID) = conf
        .getPlayerConfig(player)
        .server.friends.outgoingRequests
        .toList()

    override fun getIncomingRequests(player: UUID) = conf
        .getPlayerConfig(player)
        .server.friends.incomingRequests
        .toList()


    override fun addFriend(player: Player, newFriend: Player): Boolean = addFriend(player, newFriend.uniqueId, canBypassFriendLimit(newFriend))
    override suspend fun addFriendAsync(player: Player, newFriend: UUID): Boolean = addFriend(player, newFriend, canBypassFriendLimitAsync(newFriend))
    private fun addFriend(player: Player, newFriend: UUID, canFriendBypass: Boolean) : Boolean {
        val own = conf.getPlayerConfig(player.uniqueId)
        val other = conf.getPlayerConfig(newFriend)
        val ownFriends = own.server.friends.friends
        val otherFriends = other.server.friends.friends

        if (maxNumberOfFriends > -1 && ownFriends.size >= maxNumberOfFriends && !canBypassFriendLimit(player)) return false
        else if (ownFriends.contains(newFriend)) return false
        else if (maxNumberOfFriends > -1 && otherFriends.size >= maxNumberOfFriends && !canFriendBypass) return false

        ownFriends.add(newFriend)
        otherFriends.add(player.uniqueId)
        return true
    }

    override fun addRequest(player: UUID, friendToRequest: UUID) : Boolean {
        val own = conf.getPlayerConfig(player)
        val other = conf.getPlayerConfig(friendToRequest)
        val ownFriends = own.server.friends.friends
        val ownOut = own.server.friends.outgoingRequests
        val ownIn = own.server.friends.incomingRequests
        val otherIn = other.server.friends.incomingRequests

        if (blocksRequests(friendToRequest) || ownOut.contains(friendToRequest) || ownIn.contains(friendToRequest) || ownFriends.contains(friendToRequest)) return false

        ownOut.add(friendToRequest)
        otherIn.add(player)

        return true
    }

    override fun removeFriend(player: UUID, friendToRemove: UUID) : Boolean {
        val own = conf.getPlayerConfig(player)
            .server.friends.friends
            .remove(friendToRemove)

        val other = conf.getPlayerConfig(friendToRemove)
            .server.friends.friends
            .remove(player)

        return own && other
    }

    override fun removeRequest(player: UUID, requestToRemove: UUID) : Boolean {
        val own = conf.getPlayerConfig(player)
        val other = conf.getPlayerConfig(requestToRemove)
        val ownIn = own.server.friends.incomingRequests
        val ownOut = own.server.friends.outgoingRequests
        val otherIn = other.server.friends.incomingRequests
        val otherOut = other.server.friends.outgoingRequests

        return listOf(ownIn.remove(requestToRemove), ownOut.remove(requestToRemove), otherIn.remove(player), otherOut.remove(player))
            .reduce { a, b -> a || b }
    }

    override fun hasFriend(player: UUID, friendToQuery: UUID) = conf
        .getPlayerConfig(player)
        .server.friends.friends
        .contains(friendToQuery)

    override fun hasRequest(player: UUID, requestToQuery: UUID) : Boolean {
        val own = conf.getPlayerConfig(player)
        val incoming = own.server.friends.incomingRequests
        val outgoing = own.server.friends.outgoingRequests

        return listOf(incoming, outgoing)
            .flatten()
            .contains(requestToQuery)
    }

    override fun hasIncomingRequest(player: UUID, requestToQuery: UUID) = conf
        .getPlayerConfig(player)
        .server.friends.incomingRequests
        .contains(requestToQuery)

    override fun hasOutgoingRequest(player: UUID, requestToQuery: UUID) = conf
        .getPlayerConfig(player)
        .server.friends.outgoingRequests
        .contains(requestToQuery)

    override fun allowsRequests(player: UUID) = conf
        .getPlayerConfig(player)
        .server.friends.receiveInvites

    override fun blocksRequests(player: UUID) = !allowsRequests(player)

    override fun canBypassFriendLimit(player: Player) = main.perms.hasPermission(player, "api.friend.bypass-limit")
    override suspend fun canBypassFriendLimitAsync(uuid: UUID) = main.perms.hasPermissionAsync(uuid, "api.friend.bypass-limit")
}