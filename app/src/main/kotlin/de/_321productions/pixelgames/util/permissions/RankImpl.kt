package de._321productions.pixelgames.util.permissions

import de._321productions.pixelgames.Main
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.Style
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import net.luckperms.api.LuckPerms
import net.luckperms.api.model.group.Group
import net.luckperms.api.node.NodeType
import net.luckperms.api.node.types.InheritanceNode
import net.luckperms.api.node.types.PermissionNode
import net.luckperms.api.query.QueryOptions
import org.bukkit.permissions.Permission

/**
 * Eine Util-Klasse, die Informationen über einen Spielerrang enthält. <br></br>
 * Sie wird vom [PermissionHandlerImpl] geladen.
 * @author 321Productions
 */
class RankImpl internal constructor(private val plugin: Main, val group: Group, private val lp: LuckPerms): Rank {

    override val weight = group.weight.orElse(0)
    override val name = group.name
    override val displayName = group.displayName?.replace('&', '§') ?: Component.text(name)
    override val prefix: TextComponent
    override val suffix: TextComponent
    override val style: Style

    val nodes: Map<String, Boolean>
        field = mutableMapOf<String, Boolean>()

    val subGroups: List<String>
        field = mutableListOf<String>()

    init {
        //Prefix
        val pre = group.getNodes(NodeType.PREFIX)
        prefix = if (!pre.isEmpty()) pre.stream().toList()[0].metaValue.replace('&', '§')
        else ""


        //Suffix
        val s = group.getNodes(NodeType.SUFFIX)
        suffix = if (!s.isEmpty()) pre.stream().toList()[0].metaValue.replace('&', '§')
        else ""


        //Farbe
        if (prefix.startsWith("§")) {
            var index = 1
            val builder = StringBuilder("§")
            builder.append(prefix[index])
            index++

            while (index < prefix.length && prefix[index] == '§') {
                index++
                builder.append(prefix[index])
                index++
            }

            style = LegacyComponentSerializer.legacySection().deserialize(builder.toString()).style()
        } else {
            style = Style.style(NamedTextColor.GRAY)
        }
    }

    fun loadPermissions() {
        //Nodes rekursiv einlesen
        val names = mutableListOf<String>()
        val children = mutableListOf<Map.Entry<String, Boolean>>()
        var g: Group?
        var i: InheritanceNode
        var perm: Permission?
        var child: Map.Entry<String, Boolean>

        subGroups.clear()
        nodes.clear()


        for (n in group.resolveInheritedNodes(QueryOptions.nonContextual())) {
            if (nodes.containsKey(n.key)) continue  //Wenn der Node bereits enthalten ist

            if (n.type === NodeType.INHERITANCE) { //Wenn es eine Gruppe ist
                i = n as InheritanceNode
                g = lp.groupManager.getGroup(i.groupName)
                plugin.logger.info("[Rank " + group.name + "]: Loading Group " + i.groupName)
                if (!names.contains(i.groupName) && g != null) names.add(i.groupName)
            } else if (n is PermissionNode && n.value) { //Permission-Node mit evtl Kindern
                nodes[n.key] = n.value //Normaler Knoten, einfügen
                perm = plugin.server.pluginManager.getPermission(n.key)
                if (perm != null) {
                    children.addAll(perm.children.entries)

                    while (children.isNotEmpty()) { //Kinder rekursiv durchgehen (Tiefensuche)
                        child = children.removeAt(0)
                        if (!nodes.containsKey(child.key)) nodes[child.key] = child.value

                        perm = plugin.server.pluginManager.getPermission(child.key)
                        if (perm != null) children.addAll(0, perm.children.entries)
                    }
                }
            } else {
                nodes[n.key] = n.value //Normaler Knoten, einfügen
            }
        }

        subGroups.clear()
        subGroups.addAll(names)
    }

    /**
     * Gibt den Wert einer Permission zurück
     * @param permission Die Permission
     * @return Den Wert, oder `false`, wenn die Permission nicht vorhanden ist
     */
    fun hasPermission(permission: String) = nodes.getOrDefault(permission, false)

    /**
     * Frägt ab, ob dieser Rang vom gegebenen erbt
     * @param group Der Name des abzufragenden Ranges
     * @return Ob dieser Rang vom gegebenen erbt
     */
    fun hasSubGroup(group: String) = subGroups.contains(group)

    /**
     * Frägt ab, ob dieser Rang vom gegebenen erbt
     * @param group Der abzufragende Rang
     * @return Ob dieser Rang vom gegebenen erbt
     */
    fun hasSubGroup(group: RankImpl) = hasSubGroup(group.name)

    /**
     * Gibt zurück, ob eine Permission definiert wird
     * @param permission Die Permission
     * @return Ob sie vom Rang definiert wird
     */
    fun definesPermission(permission: String) = nodes.containsKey(permission)

    fun toDisplayString() = ("$name $displayName $prefix $suffix $weight $style").replace('§', '&')

    /**
     * Testet einen Rang nach der Luckperms Permission ("group.&lt;name&gt;")
     * oder der LuckPerms [Group]
     */
    override fun equals(other: Any?): Boolean {
        when (other) {
            is String -> {
                return if (other.startsWith("group.")) name == other.substring(6)
                else name == other
            }

            is Group -> {
                return group == other
            }

            is DefaultRank -> {
                return name == other.rankName
            }

            else -> return super.equals(other)
        }
    }
}
