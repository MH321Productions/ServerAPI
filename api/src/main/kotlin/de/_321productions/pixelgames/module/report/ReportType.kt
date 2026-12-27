package de._321productions.pixelgames.module.report

import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.api.server.ServerSubPlugin

/**
 * This class defines a report reason.
 *
 * Every sub-plugin may define own reasons, which can only be selected,
 * when the player is in control of the sub-plugin.
 * The API defines common reasons like hacking or bug using.
 * These mustn't be defined twice.
 *
 * @see SubPlugin.isPlayerInGame
 * @see standardReasons
 *
 * @author 321Productions
 */
class ReportType {

    val subPlugin: SubPlugin?
    val name: String
    val internalName: String

    val pluginName: String
        get() = subPlugin?.name ?: "?"

    val safePlugin: SubPlugin
        get() = subPlugin ?: ServerSubPlugin.instance

    /**
     * Indicates, whether the reason is fully loaded/valid
     */
    val isValid: Boolean
        get() = subPlugin != null || name.isNotEmpty()

    val isStandard: Boolean
        get() = standardReasons.contains(this)

    /**
     * Creates a report reason
     * @param subPlugin The plugin registering the reason
     * @param name The display name of the reason, which mods/sups can see
     * @param internalName The internal name that gets saved. It has to be unique and follow this structure: `<plugin>.<reason>` (no spaces, lowercase)
     *
     * @author 321Productions
     */
    constructor(subPlugin: SubPlugin, name: String, internalName: String) {
        this.subPlugin = subPlugin
        this.name = name
        this.internalName = internalName
    }

    /**
     * **Internal**: Create an invalid reason when the real reason is not yet loaded
     */
    constructor(internalName: String) {
        subPlugin = null
        name = internalName
        this.internalName = internalName
    }

    companion object {
        @JvmField
        val Hacking = ReportType(ServerSubPlugin.instance, "Hacking", "server.hacking")
        @JvmField
        val Chat = ReportType(ServerSubPlugin.instance, "Chat", "server.chat")
        @JvmField
        val Bugusing = ReportType(ServerSubPlugin.instance, "Bugusing", "server.bugusing")
        @JvmField
        val Skin = ReportType(ServerSubPlugin.instance, "Skin", "server.skin")
        @JvmField
        val Username = ReportType(ServerSubPlugin.instance, "Username", "server.name")

        @JvmField
        val standardReasons: List<ReportType> = listOf(Bugusing, Chat, Hacking, Skin, Username)
    }
}
