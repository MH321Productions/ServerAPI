package io.github.mh321productions.serverapi.module.party

/**
 * The possible responses when a player wants to invite another player into his own party
 */
enum class InvitationCreationResult {
    /**
     * The invitation was successfully created
     */
    Created,

    /**
     * The invited player is already in a party
     */
    AlreadyInParty,

    /**
     * The invited player is already invited by the player
     */
    AlreadyInvited
}