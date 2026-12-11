package io.github.mh321productions.serverapi.util.config

import io.github.mh321productions.serverapi.util.annotations.DoNotDocument
import org.bukkit.configuration.file.FileConfiguration

@DoNotDocument
class PluginConfig(config: FileConfiguration) {

    class Modules(config: FileConfiguration) {

        class Friend(config: FileConfiguration) {

            @JvmField
            val maxFriends = config.getInt("modules.friend.maxFriends")
            @JvmField
            val friendsPerPage = config.getInt("modules.friend.friendsPerPage")

        }

        class Party(config: FileConfiguration) {

            @JvmField
            val maxMembers = config.getInt("modules.party.maxMembers")

            @JvmField
            val inviteTimeoutSeconds = config.getInt("modules.party.inviteTimeoutSeconds")
        }

        @JvmField
        val friend = Friend(config)

        @JvmField
        val party = Party(config)
    }

    @JvmField
    val modules = Modules(config)
}