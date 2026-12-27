package de._321productions.pixelgames.module.report.command

import com.mojang.brigadier.Command.SINGLE_SUCCESS
import com.mojang.brigadier.arguments.IntegerArgumentType.getInteger
import com.mojang.brigadier.arguments.IntegerArgumentType.integer
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import com.mojang.brigadier.tree.LiteralCommandNode
import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.command.CmdErrors
import de._321productions.pixelgames.command.CommandProvider
import de._321productions.pixelgames.command.getArgument
import de._321productions.pixelgames.module.report.ReportModule
import de._321productions.pixelgames.module.report.ReportModuleImpl
import de._321productions.pixelgames.util.collection.getPageCount
import de._321productions.pixelgames.util.collection.paginate
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands.argument
import io.papermc.paper.command.brigadier.Commands.literal
import io.papermc.paper.command.brigadier.argument.ArgumentTypes.uuid
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.entity.Player
import java.util.*
import java.util.concurrent.CompletableFuture

class ReportsCommand(private val main: Main, private val api: ApiImpl, private val module: ReportModuleImpl) : CommandProvider {

    override val command: LiteralCommandNode<CommandSourceStack> = literal("reportlist")
        .requires { it.sender is Player && it.sender.hasPermission("api.report.manage") }
        .then(literal("list")
            .then(argument("page", integer(1))
                .executes { listReports(it, getInteger(it, "page")) }
            )
            .executes { listReports(it) }
        )
        .then(literal("show")
            .then(argument("id", uuid())
                .suggests(::suggestReportUuids)
                .executes { showReport(it, it.getArgument("id")) }
            )
        )
        .then(literal("sanction")
            .then(argument("id", uuid())
                .suggests(::suggestReportUuids)
                .executes { sanctionReport(it, it.getArgument("id")) }
            )
        )
        .then(literal("free")
            .then(argument("id", uuid())
                .suggests(::suggestReportUuids)
                .executes { freeReport(it, it.getArgument("id")) }
            )
        )
        .build()

    override val description = "Verwaltet eingegangene Reports (für Mods/Sups)"
    override val aliases = listOf("reports")

    private val msg = Msg()

    //region List
    private fun listReports(context: CommandContext<CommandSourceStack>, page: Int = 1): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val entriesPerPage = main.conf.modules.friend.friendsPerPage
        val max = module.getEntries().getPageCount(entriesPerPage)

        if (page !in 1..<max) {
            if (max == 0) throw msg.reportEmpty.create()
            else throw CmdErrors.pageRangeError.create(page)
        }

        val message = text()
            .append(text("----------", NamedTextColor.DARK_GRAY))
            .append(text("Reports", NamedTextColor.RED))
            .append(text(": ", NamedTextColor.DARK_GRAY))
            .append(text("Seite ", NamedTextColor.GRAY))
            .append(text(page + 1, NamedTextColor.YELLOW))
            .append(text(" von ", NamedTextColor.GRAY))
            .append(text(max, NamedTextColor.YELLOW))
            .append(text("----------\n\n", NamedTextColor.DARK_GRAY))

        module.getEntries()
            .paginate(page, entriesPerPage)
            .forEach { message.append(it.listComponent) }

        message.append(msg.lineBottom)

        player.sendMessage(message)

        return SINGLE_SUCCESS
    }
    //endregion

    //region Show/Sanction/Free
    private fun showReport(context: CommandContext<CommandSourceStack>, id: UUID): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val entry = module.getEntry(id) ?: throw msg.noReport.create()

        player.sendMessage(entry.showComponent)

        return SINGLE_SUCCESS
    }

    private fun sanctionReport(context: CommandContext<CommandSourceStack>, id: UUID): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val entry = module.getEntry(id) ?: throw msg.noReport.create()

        module.sanctionEntry(entry)
        player.sendMessage(msg.reportSanctioned)

        return SINGLE_SUCCESS
    }

    private fun freeReport(context: CommandContext<CommandSourceStack>, id: UUID): Int {
        if (context.source.sender !is Player) throw CmdErrors.onlyPlayers.create()

        val player = context.source.sender as Player
        val entry = module.getEntry(id) ?: throw msg.noReport.create()

        module.freeEntry(entry)
        player.sendMessage(msg.reportDeleted)

        return SINGLE_SUCCESS
    }

    private fun suggestReportUuids(context: CommandContext<CommandSourceStack>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        if (context.source.sender is Player) {
            module.getEntries()
                .filter { it.id.toString().startsWith(builder.remainingLowerCase, true) }
                .forEach { builder.suggest(it.id.toString()) }
        }

        return builder.buildFuture()
    }
    //endregion

    //region Messages
    class Msg {
        val noReport = CmdErrors.simpleComponentException(ReportModule.prefix.asComponent().append(text("Es gibt keinen Report mit dieser ID!", NamedTextColor.RED)))
        val reportEmpty = CmdErrors.simpleComponentException(ReportModule.prefix.asComponent().append(text("Es sind keine Reports vorhanden", NamedTextColor.GRAY)))
        val reportDeleted = text()
            .append(ReportModule.prefix)
            .append(text("Der Report wurde gelöscht. Der Spieler wird aus der Reportliste ", NamedTextColor.GRAY))
            .append(text("entfernt", NamedTextColor.GREEN))
            .append(text(".", NamedTextColor.GRAY))
            .build()
        val reportSanctioned = text()
            .append(ReportModule.prefix)
            .append(text("Der Report wurde als ", NamedTextColor.GRAY))
            .append(text("bestraft", NamedTextColor.DARK_RED, TextDecoration.BOLD))
            .append(text(" markiert. Die Bestrafung liegt nun bei dir.", NamedTextColor.GRAY))
            .build()
        val lineBottom = text("---------------------------------------", NamedTextColor.DARK_GRAY)
    }
    //endregion
}