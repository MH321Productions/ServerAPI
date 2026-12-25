package de._321productions.pixelgames.util.config

import org.bukkit.configuration.file.FileConfiguration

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

        class Realtime(config: FileConfiguration) {

            @JvmField
            val tz = config.getString("modules.realtime.tz") ?: "Europe/Berlin"
        }

        @JvmField
        val friend = Friend(config)

        @JvmField
        val party = Party(config)

        @JvmField
        val realtime = Realtime(config)
    }

    @JvmField
    val modules = Modules(config)
}