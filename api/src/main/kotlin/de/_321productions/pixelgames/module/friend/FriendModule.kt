package de._321productions.pixelgames.module.friend

import de._321productions.pixelgames.module.Module
import de._321productions.pixelgames.util.message.MessagePrefix
import de._321productions.pixelgames.module.config.ConfigModule
import de._321productions.pixelgames.module.config.server.ServerFriendConfig
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import java.util.UUID

/**
 * The friend module is a wrapper for the [ServerFriendConfig] entry of the [ConfigModule].
 *
 * No registration is needed for this module.
 *
 * @author 321Productions
 */
interface FriendModule: Module {

    companion object {
        /**
         * The Prefix used by the /friend command and the module itself
         *
         * @author 321Productions
         */
        val msgPrefix = MessagePrefix(Component.text("Freunde", NamedTextColor.GREEN), MessagePrefix.PrefixFormat.Main)
    }

    /**
     * The maximum number a normal player can have (They need the `api.friend.bypass-limit` permission to bypass this).
     *
     * @author 321Productions
     */
    val maxNumberOfFriends : Int

    /**
     * Queries the friends of an online player
     *
     * @param player The UUID of the player
     * @return The UUIDs of the player's friends
     *
     * @author 321Productions
     */
    fun getFriends(player: UUID): List<UUID>

    /**
     * Queries the outgoing friend requests of an online player
     *
     * @param player The UUID of the player
     * @return The UUIDs of the players the player sent requests out to
     *
     * @author 321Productions
     */
    fun getOutgoingRequests(player: UUID): List<UUID>

    /**
     * Queries the incoming friend requests of an online player
     *
     * @param player The UUID of the player
     * @return The UUIDs of the players who sent the player a request
     *
     * @author 321Productions
     */
    fun getIncomingRequests(player: UUID): List<UUID>

    /**
     * Tries to add a friend to a player (without sending a friend request).
     * It performs three checks:
     *
     * 1. Is there a friend limit? (passes on false)
     * 2. Has the player the maximum amount of friends? (passes on false)
     * 3. Can the player bypass the limit (permission api.friend.bypass-limit)? (passes on true)
     *
     * If any check passes, the friend is added.
     * This does **not** send messages to the players
     *
     * @param player The requesting player
     * @param newFriend The friend to be added to [player]
     *
     * @return Whether the friend is added
     * @see addRequest
     * @author 321Productions
     */
    fun addFriend(player: Player, newFriend: Player): Boolean

    /**
     * Tries to add a friend to a player asynchronous (without sending a friend request).
     * It performs three checks:
     *
     * 1. Is there a friend limit? (passes on false)
     * 2. Has the player the maximum amount of friends? (passes on false)
     * 3. Can the player bypass the limit (permission api.friend.bypass-limit)? (passes on true)
     *
     * If any check passes, the friend is added.
     * This does **not** send messages to the players
     *
     * @param player The requesting player
     * @param newFriend The UUID of the friend to be added to [player]
     *
     * @return Whether the friend is added
     * @see addRequest
     * @author 321Productions
     */
    suspend fun addFriendAsync(player: Player, newFriend: UUID): Boolean

    /**
     * Tries to add a request from [player] to [friendToRequest].
     * This does **not** send messages to the players.
     *
     * @param player The UUID of the requesting player
     * @param friendToRequest The UUID of the player to send the request to
     *
     * @return `true` when the request could be made
     *
     * `false` when the request is already made
     * or when [friendToRequest] has already sent a request to [player]
     */
    fun addRequest(player: UUID, friendToRequest: UUID) : Boolean

    /**
     * Removes a friend from a player.
     * This does **not** send messages to the players.
     *
     * @param player The UUID of the requesting player
     * @param friendToRemove The UUID of the friend to remove
     *
     * @return Whether the friend is removed
     * @author 321Productions
     */
    fun removeFriend(player: UUID, friendToRemove: UUID) : Boolean

    /**
     * Withdraw/Reject a friend request from a player.
     * This does **not** send messages to the players.
     *
     * @param player The UUID of the requesting player
     * @param requestToRemove The UUID of the player who sent the request to remove
     *
     * @return Whether the request could be removed
     * @author 321Productions
     */
    fun removeRequest(player: UUID, requestToRemove: UUID) : Boolean

    /**
     * Queries whether two players are friends
     *
     * @param player The UUID of the requesting player
     * @param friendToQuery The UUID of the friend to query
     *
     * @return Whether the two are friends
     * @author 321Productions
     */
    fun hasFriend(player: UUID, friendToQuery: UUID): Boolean

    /**
     * Queries whether there is a request between to players (doesn't matter who requested who).
     *
     * This combines [hasIncomingRequest] and [hasOutgoingRequest], the logic is:
     * ```hasRequest(a, b) = hasIncomingRequest(a, b) || hasOutgoingRequest(a, b)```
     *
     * @param player The UUID of the requesting player
     * @param requestToQuery The UUID of the player to query
     *
     * @return Whether either of the players has sent a request to the other
     *
     * @see hasIncomingRequest
     * @see hasOutgoingRequest
     * @author 321Productions
     */
    fun hasRequest(player: UUID, requestToQuery: UUID): Boolean

    /**
     * Queries whether [requestToQuery] has sent a request to [player].
     *
     * @param player The UUID of the requesting player
     * @param requestToQuery The UUID of the player to query the request
     *
     * @return Whether [requestToQuery] has sent a request to [player]
     *
     * @see hasOutgoingRequest
     * @see hasRequest
     * @author 321Productions
     */
    fun hasIncomingRequest(player: UUID, requestToQuery: UUID): Boolean

    /**
     * Queries whether [player] has sent a request to [requestToQuery].
     *
     * @param player The UUID of the requesting player
     * @param requestToQuery The UUID of the player to query the request
     *
     * @return Whether [player] has sent a request to [requestToQuery]
     *
     * @see hasIncomingRequest
     * @see hasRequest
     * @author 321Productions
     */
    fun hasOutgoingRequest(player: UUID, requestToQuery: UUID): Boolean

    /**
     * Queries whether [player] allows incoming friend requests (this is a user setting)
     *
     * @param player The UUID of the player to query
     * @return Whether the player allows incoming friend requests
     *
     * @see ServerFriendConfig.receiveInvites
     * @see blocksRequests
     *
     * @author 321Productions
     */
    fun allowsRequests(player: UUID): Boolean

    /**
     * Queries whether [player] blocks incoming friend requests (this is a user setting)
     *
     * @param player The UUID of the player to query
     * @return Whether the player blocks incoming friend requests
     *
     * @see ServerFriendConfig.receiveInvites
     * @see allowsRequests
     * @author 321Productions
     */
    fun blocksRequests(player: UUID): Boolean

    /**
     * Queries whether a player can bypass a friend limit.
     *
     * This queries the permission `api.friend.bypass-limit`.
     *
     * @param player The player to query
     * @return Whether the player can bypass the friend limit
     *
     * @see canBypassFriendLimitAsync
     * @author 321Productions
     */
    fun canBypassFriendLimit(player: Player): Boolean

    /**
     * Checks whether a player can bypass a friend limit asynchronously.
     *
     * This queries the permission `api.friend.bypass-limit`.
     *
     * @param uuid The UUID of the player to query
     * @return Whether the player can bypass the friend limit
     *
     * @see canBypassFriendLimit
     * @author 321Productions
     */
    suspend fun canBypassFriendLimitAsync(uuid: UUID): Boolean
}