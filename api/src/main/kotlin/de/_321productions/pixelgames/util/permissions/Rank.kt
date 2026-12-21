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
}