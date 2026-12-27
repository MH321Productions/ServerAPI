package de._321productions.pixelgames.module.report

import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.module.Module
import de._321productions.pixelgames.util.message.MessagePrefix
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.entity.Player
import java.util.UUID

/**
 * The Report Module manages user-submitted reports via the `/report <player> <reason>` command.
 * Every sub-plugin may define own report reasons.
 *
 * Implementation guide:
 *
 * 1. Register your sub-plugin with the module
 * 2. Register your own report reasons with [addReasons], if needed
 *
 * @author 321Productions
 */
interface ReportModule : Module {

    companion object {
        @JvmField
        val prefix: MessagePrefix = MessagePrefix(Component.text("Report", NamedTextColor.RED), MessagePrefix.PrefixFormat.Main)
    }

    /**
     * Add own report reasons, defined by a sub-plugin
     *
     * @param sub The sub-plugin defining the new reasons
     * @param reasons The reasons to add
     *
     * @author 321Productions
     */
    fun addReasons(sub: SubPlugin, reasons: List<ReportType>)

    /**
     * Removes the previously defined report reasons. This **doesn't remove** the reports associated with those reasons.
     *
     * @param sub The sub-plugin defining the reasons
     * @param reasons The reasons to remove
     *
     * @author 321Productions
     */
    fun removeReasons(sub: SubPlugin, reasons: List<ReportType>)

    /**
     * Queries all report reasons usable in the control of a sub-plugin
     *
     * @param sub The sub-plugin of which to use the reasons (along the [standard reasons][ReportType.standardReasons]) or `null`
     *
     * @return The [standard reasons][ReportType.standardReasons] and the defined reasons of [sub], if any
     * @author 321Productions
     */
    fun getReasons(sub: SubPlugin?): List<ReportType>

    /**
     * Queries a loaded report reason. If the reason is not loaded yet, an invalid reason is returned
     *
     * @param internalName The internal (unique) name
     * @return The loaded reason or an invalid one (check with [ReportType.isValid])
     * @author 321Productions
     */
    fun getInvalidReason(internalName: String): ReportType

    /**
     * Queries a loaded report reason. If the reason is not loaded yet, `null` is returned
     *
     * @param displayName The display name of the reason
     * @return The loaded reason or `null`
     *
     * @see ReportType.name
     * @author 321Productions
     */
    fun getReason(displayName: String): ReportType?

    /**
     * Creates and registers a new report entry.
     *
     * @param reported The reported player
     * @param reporter The player submitting the report
     * @param reason The report reason
     *
     * @return The created report entry
     * @author 321Productions
     */
    fun registerEntry(reported: Player, reporter: Player, reason: ReportType): ReportEntry

    /**
     * Sanctions a registered report entry.
     *
     * The actual penalty is for the mods/sups to decide (not my problem ;D). The sactioned report will be
     * added to the stats of the reported player. If the report **was not registered before**, nothing happens.
     *
     * @param entry The entry to sanction
     * @see registerEntry
     * @author 321Productions
     */
    fun sanctionEntry(entry: ReportEntry)

    /**
     * Removes a report entry without any penalty.
     *
     * If the report **was not registered before**, nothing happens.
     *
     * @param entry The entry to remove
     * @see registerEntry
     * @author 321Productions
     */
    fun freeEntry(entry: ReportEntry)

    /**
     * Queries a report entry with a given id. If none was found, `null` is returned
     *
     * @param id The id of the entry
     * @return The entry or `null`
     *
     * @see ReportEntry.id
     * @author 321Productions
     */
    fun getEntry(id: UUID): ReportEntry?

    /**
     * Queries all loaded report entries
     * @return All loaded entries
     * @author 321Productions
     */
    fun getEntries(): List<ReportEntry>
}