package de._321productions.pixelgames.module.report

import de._321productions.pixelgames.api.SubPlugin
import net.kyori.adventure.text.TextComponent
import org.bukkit.Location
import java.time.ZonedDateTime
import java.util.*

/**
 * This class describes a report entry.
 *
 * It gets created by the players and can be reviewed by the sups/mods.
 * Those can mark the entry either as `sanctioned` or `not sanctioned`.
 * The penalty is up to them to decide and not my problem ;D.
 * Once a report is processed, it gets added to the reported player's statistics
 *
 * @author 321Productions
 */
interface ReportEntry {

    /**
     * The unique id of the entry
     */
    val id: UUID

    /**
     * The report reason. It can be changed when an invalid reason gets registered later
     */
    val type: ReportType

    /**
     * The time of the report submission
     */
    val time: ZonedDateTime

    /**
     * The UUID of the reported player
     */
    val reportedPlayer: UUID

    /**
     * The UUID of the reporting player
     */
    val reporter: UUID

    /**
     * The location of the reported player at the time of submission
     */
    val loc: Location

    /**
     * The name of the world (doesn't have to be the actual world name (see [SubPlugin.getWorldName]))
     */
    val worldName: String

    /**
     * The name of the sub-plugin that defined the report reason
     */
    val subName: String

    /**
     * This component gets sent when a player runs `/reportlist show <id>`
     *
     * @author 321Productions
     */
    val showComponent: TextComponent

    /**
     * This component gets sent when a player runs `/reportlist show [page]`
     *
     * @author 321Productions
     */
    val listComponent: TextComponent

    /**
     * This string can be used in a log or the console.
     *
     * [toString] returns this string.
     *
     * @author 321Productions
     */
    val logString: String

    /**
     * This serialized string gets saved by the plugin.
     *
     * @author 321Productions
     */
    val saveString: String
}