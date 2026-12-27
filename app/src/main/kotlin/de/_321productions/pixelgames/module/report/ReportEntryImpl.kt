package de._321productions.pixelgames.module.report

import de._321productions.pixelgames.util.formatting.StringFormatter.formatChatLocation
import de._321productions.pixelgames.util.formatting.StringFormatter.formatDateTime
import de._321productions.pixelgames.util.formatting.StringFormatter.formatDateTimeSave
import de._321productions.pixelgames.util.formatting.StringFormatter.formatLocation
import de._321productions.pixelgames.util.formatting.StringReader
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.event.ClickEvent.openUrl
import net.kyori.adventure.text.event.ClickEvent.runCommand
import net.kyori.adventure.text.event.HoverEvent.showText
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.Player
import java.time.ZonedDateTime
import java.util.*

data class ReportEntryImpl(
    override val id: UUID, override var type: ReportType, override val time: ZonedDateTime,
    override val reportedPlayer: UUID, override val reporter: UUID, override val loc: Location,
    override val worldName: String, override val subName: String
): ReportEntry {

    /**
     * Creates a new entry
     * @param reported The reported player
     * @param reporter The player submitting the report
     * @param reason The reason
     */
    constructor(reported: Player, reporter: Player, reason: ReportType) : this(
        UUID.randomUUID(), reason, ZonedDateTime.now(),
        reported.uniqueId, reporter.uniqueId, reported.location, reason.safePlugin.getWorldName(reported.location.world),
        reason.pluginName
    )

    private val title = text("\nReport ", NamedTextColor.RED).append(text(id.toString(), NamedTextColor.AQUA))
    private val timeComp = text("\nZeitpunkt", NamedTextColor.GRAY).append(dp).append(text(formatDateTime(time)))
    private val locComp = text("\nPosition", NamedTextColor.GRAY).append(dp).append(text(formatChatLocation(loc, false), NamedTextColor.LIGHT_PURPLE))
    private val worldComp = text("\nWeltname", NamedTextColor.GRAY).append(dp).append(text(worldName, NamedTextColor.DARK_AQUA))
    private val subComp = text("\nPlugin", NamedTextColor.GRAY).append(dp).append(text(subName, NamedTextColor.DARK_AQUA))
    private val sanctionComp = text("\n\n[Bestrafen] ", NamedTextColor.DARK_RED).clickEvent(runCommand(sanctionCmd + id)).hoverEvent(sanctionHover)
    private val freeComp = text("[Löschen]", NamedTextColor.DARK_GREEN).clickEvent(runCommand(freeCmd + id)).hoverEvent(freeHover)
    private val reasonComp: TextComponent
        get() = text("\nGrund", NamedTextColor.GRAY).append(dp).append(text(type.name, NamedTextColor.DARK_RED))

    /**
     * This component gets sent when a player runs `/reportlist show <id>`
     *
     * @author 321Productions
     */
    override val showComponent: TextComponent
        get() = headerFooter.append(title)
            .append(reportedTitle).append(toNameMCComponent(reportedPlayer))
            .append(reporterTitle).append(toNameMCComponent(reporter))
            .append(timeComp).append(reasonComp).append(locComp).append(worldComp)
            .append(subComp).append(sanctionComp).append(freeComp).append(headerFooter)

    /**
     * This component gets sent when a player runs `/reportlist show [page]`
     *
     * @author 321Productions
     */
    override val listComponent: TextComponent
        get() = text('[', NamedTextColor.DARK_GRAY)
            .append(text(formatDateTime(time), NamedTextColor.GRAY))
            .append(text("] [", NamedTextColor.DARK_GRAY))
            .append(text(Bukkit.getOfflinePlayer(reportedPlayer).name ?: "null", NamedTextColor.YELLOW))
            .append(text("] [", NamedTextColor.DARK_GRAY))
            .append(text(type.name, NamedTextColor.DARK_RED))
            .append(text("]\n\n", NamedTextColor.DARK_GRAY))
            .clickEvent(runCommand(showCmd + id)).hoverEvent(listHover) //TODO: Maybe relocate events

    /**
     * This string can be used in a log or the console.
     *
     * [toString] returns this string.
     *
     * @author 321Productions
     */
    override val logString: String
        get() = buildString {
            append(Bukkit.getOfflinePlayer(reporter).name)
            append(" -> ")
            append(Bukkit.getOfflinePlayer(reportedPlayer).name)
            append(": ")
            append(type.internalName)
            append(", ")
            append(formatDateTime(time))
        }

    /**
     * This serialized string gets saved by the plugin and is loaded by [load].
     *
     * @author 321Productions
     */
    override val saveString: String
        get() = buildString {
            append(id.toString())
            append(':')

            append(type.internalName)
            append(':')

            append(formatDateTimeSave(time))
            append(':')

            append(reportedPlayer.toString())
            append(':')

            append(reporter.toString())
            append(':')

            append(formatLocation(loc))
            append(':')

            append(worldName)
            append(':')

            append(subName)
        }

    override fun toString() = logString

    companion object {
        private val listHover = showText(text("Klicken, um mehr anzuzeigen"))
        private val nameMCHover = showText(text("Klicken, um das NameMC-Profil anzuzeigen"))
        private val sanctionHover = showText(text("Klicken, um den Report als \"bestraft\" zu markieren"))
        private val freeHover = showText(text("Klicken, um den Report als \"nicht bestraft\" zu markieren"))

        private const val nameMCUrl = "https://de.namemc.com/search?q="
        private const val sanctionCmd = "/reportlist sanction "
        private const val freeCmd = "/reportlist free "
        private const val showCmd = "/reportlist show "

        private val dp = text(": ", NamedTextColor.DARK_GRAY)
        private val reportedTitle = text("\nReportet wurde", NamedTextColor.GRAY).append(dp)
        private val reporterTitle = text("\nVon", NamedTextColor.GRAY).append(dp)
        private val headerFooter = text("\n-------------------------------------------", NamedTextColor.DARK_GRAY)

        /**
         * Internal: Loads a registered entry from a serialized form
         *
         * @param entryLine The serialized line
         * @param module The report module
         * @throws IllegalArgumentException If the line is no report entry
         *
         * @author 321Productions
         */
        fun load(entryLine: String, module: ReportModule): ReportEntryImpl {
            val comp = entryLine.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            require(comp.size == 8) { "Die Zeile \"$entryLine\" ist kein gültiger Report-Eintrag" }


            //Deserialize
            val id = UUID.fromString(comp[0])
            val type = module.getInvalidReason(comp[1])
            val time = StringReader.readDateTime(comp[2])!!
            val reportedPlayer = UUID.fromString(comp[3])
            val reporter = UUID.fromString(comp[4])
            val loc = StringReader.readLocation(comp[5])!!
            val worldName = comp[6]
            val subName = comp[7]


            return ReportEntryImpl(id, type, time, reportedPlayer, reporter, loc, worldName, subName)
        }

        /**
         * Formats a player UUID into a [TextComponent], which redirects on a click to the [NameMC](https://namemc.com) profile of said player.
         *
         * @param id The UUID of the player to query
         * @return The generated [TextComponent]
         * @author 321Productions
         */
        fun toNameMCComponent(id: UUID): TextComponent = text(id.toString(), NamedTextColor.YELLOW).clickEvent(openUrl(nameMCUrl + id)).hoverEvent(nameMCHover)
    }
}