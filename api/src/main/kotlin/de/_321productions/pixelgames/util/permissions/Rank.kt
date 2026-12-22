package de._321productions.pixelgames.util.permissions

import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.format.Style

interface Rank {

    companion object {
        @JvmStatic
        fun sortByWeight(a: Rank, b: Rank) = b.weight.compareTo(a.weight)
    }

    val weight: Int
    val name: String
    val displayName: TextComponent
    val prefix: TextComponent
    val suffix: TextComponent
    val style: Style

    /**
     * Gibt den Wert einer Permission zurück
     * @param permission Die Permission
     * @return Den Wert, oder `false`, wenn die Permission nicht vorhanden ist
     */
    fun hasPermission(permission: String): Boolean

    /**
     * Frägt ab, ob dieser Rang vom gegebenen erbt
     * @param group Der Name des abzufragenden Ranges
     * @return Ob dieser Rang vom gegebenen erbt
     */
    fun hasSubGroup(group: String): Boolean

    /**
     * Frägt ab, ob dieser Rang vom gegebenen erbt
     * @param group Der abzufragende Rang
     * @return Ob dieser Rang vom gegebenen erbt
     */
    fun hasSubGroup(group: Rank): Boolean

    /**
     * Gibt zurück, ob eine Permission definiert wird
     * @param permission Die Permission
     * @return Ob sie vom Rang definiert wird
     */
    fun definesPermission(permission: String): Boolean
}