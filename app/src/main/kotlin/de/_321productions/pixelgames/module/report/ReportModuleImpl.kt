package de._321productions.pixelgames.module.report

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.api.server.ServerSubPlugin
import de._321productions.pixelgames.module.AbstractModule
import de._321productions.pixelgames.module.ModuleType
import de._321productions.pixelgames.module.report.command.ReportCommand
import de._321productions.pixelgames.module.report.command.ReportsCommand
import de._321productions.pixelgames.util.io.PixelIO
import de._321productions.pixelgames.util.io.PixelIO.writeLines
import org.bukkit.entity.Player
import java.io.File
import java.io.IOException
import java.util.*
import java.util.logging.Level

class ReportModuleImpl(plugin: Main, api: ApiImpl) : AbstractModule(ModuleType.Report, plugin, api), ReportModule {

    private val reasons = mutableListOf<ReportType>()
    private val entries = mutableListOf<ReportEntryImpl>()
    private val invalidEntries = mutableListOf<ReportEntryImpl>()
    private lateinit var reportFile: File

    override fun initIntern(): Boolean {
        reasons.addAll(ReportType.standardReasons)

        log.info("Lade Reportdatei")
        reportFile = File(main.filesystem.getModuleFolder(ModuleType.Report), "reports.dat")

        main.registerCommand(ReportCommand(main, api, this))
        main.registerCommand(ReportsCommand(main, api, this))

        if (reportFile.exists()) {
            try {
                PixelIO.readLines(reportFile)
                    .filter { it.isNotBlank() }
                    .forEach {
                        try {
                            registerEntry(ReportEntryImpl.load(it, this), false)
                        } catch (e: IllegalArgumentException) {
                            log.log(Level.SEVERE, "Konnte Report-Eintrag nicht laden: \"$it\"", e)
                        }
                    }
            } catch (e: IOException) {
                log.log(Level.SEVERE, "Konnte Report-Datei nicht laden: ", e)
                return false
            }
        }

        log.info("${entries.size} Einträge geladen, ${invalidEntries.size} davon bisher unvollständig")
        return true
    }

    override fun stopIntern() {
        log.info("Speichere Reportdatei")
        val lines = entries
            .map { it.saveString }

        try {
            writeLines(reportFile, lines)
            log.info("Reportdatei erfolgreich gespeichert")
        } catch (e: IOException) {
            log.log(Level.SEVERE, "Konnte Reportdatei nicht abspeichern: ", e)
        }
    }

    override fun registerSubPlugin(sub: SubPlugin, func: () -> Unit) = registerIntern(sub, func)
    override fun unregisterSubPlugin(sub: SubPlugin) = unregisterIntern(sub)

    override fun addReasons(sub: SubPlugin, reasons: List<ReportType>) {
        if (sub is ServerSubPlugin) return

        var counter = 0
        log.info("Das Sub-Plugin ${sub.name} fügt folgende Reportgründe hinzu:")
        reasons
            .filter { it.subPlugin == sub }
            .forEach {
                this.reasons.add(it)
                log.info("${it.name} (${it.internalName})")
                counter++
            }

        log.info("$counter Reportgründe hinzugefügt")

        checkNewReasons()
    }

    override fun removeReasons(sub: SubPlugin, reasons: List<ReportType>) {
        if (sub is ServerSubPlugin) return

        var counter = 0
        log.info("Das Sub-Plugin ${sub.name} entfernt folgende Reportgründe:")
        reasons
            .filter { it.subPlugin == sub }
            .forEach {
                this.reasons.remove(it)
                log.info("${it.name} (${it.internalName})")
                counter++
            }

        log.info("$counter Reportgründe entfernt")
    }

    override fun getReasons(sub: SubPlugin?): List<ReportType> {
        if (sub == null || sub is ServerSubPlugin) return ReportType.standardReasons

        return reasons
            .filter { it.subPlugin == sub || ReportType.standardReasons.contains(it) }
    }

    override fun getInvalidReason(internalName: String) = reasons.find { it.internalName.equals(internalName, ignoreCase = true) } ?: ReportType(internalName)
    override fun getReason(displayName: String) = reasons.find { it.name.equals(displayName, ignoreCase = true) }

    override fun registerEntry(reported: Player, reporter: Player, reason: ReportType) = registerEntry(ReportEntryImpl(reported, reporter, reason), true)
    private fun registerEntry(entry: ReportEntryImpl, newReport: Boolean): ReportEntryImpl {
        entries.add(entry)
        if (!entry.type.isValid) invalidEntries.add(entry)

        if (newReport) log.info("Neuer Report registriert: $entry")

        return entry
    }

    override fun sanctionEntry(entry: ReportEntry) {
        if (entries.remove(entry)) {
            log.info("Report als bestraft markiert: $entry")
            //TODO: Add to stats
        }
    }

    override fun freeEntry(entry: ReportEntry) {
        if (entries.remove(entry)) {
            log.info("Report gelöscht: $entry")
            //TODO: Add to stats
        }
    }

    override fun getEntry(id: UUID) = entries.find { it.id == id }
    override fun getEntries() = entries.toList()

    /**
     * Intern: Testet, wenn neue Gründe registriert wurden, ob unvollständige Einträge aufgelöst werden können
     */
    private fun checkNewReasons() {
        val good = mutableListOf<ReportEntryImpl>()
        for (e in invalidEntries) {
            for (type in reasons) {
                if (e.type.internalName.equals(type.internalName, ignoreCase = true)) { //Interne Namen stimmen überein
                    e.type = type
                    good.add(e)
                }
            }
        }

        invalidEntries.removeAll(good)
    }
}
