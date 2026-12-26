package de._321productions.pixelgames.module.report

import de._321productions.pixelgames.api.SubPlugin

class ReportType {

    val subPlugin: SubPlugin?
    val name: String
    val internalName: String

    val pluginName: String
        get() = subPlugin?.name ?: "?"

    /**
     * Gibt zurück, ob der Grund vollständig/gültig ist
     * @return Ob der Grund gültig ist
     */
    val isValid: Boolean
        get() = subPlugin != null || name.isNotEmpty()

    val isStandard: Boolean
        get() = standardReasons.contains(this)

    constructor(subPlugin: SubPlugin, name: String, internalName: String) {
        this.subPlugin = subPlugin
        this.name = name
        this.internalName = internalName
    }

    internal constructor(internalName: String) {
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
