package de._321productions.pixelgames.api

import de._321productions.pixelgames.module.Module
import de._321productions.pixelgames.module.ModuleType
import de._321productions.pixelgames.module.nick.NickModule
import de._321productions.pixelgames.util.permissions.PermissionHandler
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player

/**
 * The main interface of the PixelGames API.
 *
 * Von hier aus können sich die Sub-Plugins in die verschiedenen Module registrieren,
 * um mit der API zu kommunizieren und zu arbeiten.
 *
 * @author 321Productions
 */
interface ServerAPI {

    /**
     * A list of all loaded modules
     */
    val loadedModules: List<Module>

    /**
     * Checks if a module is loaded and ready
     * @param type The module type
     * @return Whether the module is ready
     */
    fun isModuleLoaded(type: ModuleType<*>): Boolean

    /**
     * Gibt ein geladenes Modul zurück, wenn es geladen ist. <br></br>
     * Hier empfiehlt sich, [ServerAPI.isModuleLoaded] <br></br>
     * zu nutzen, um einer [NullPointerException] vorzubeugen.
     * @param T Die Modulklasse
     * @param type Der Typ des gewünschten Moduls
     * @return Das geladene Modul, sonst null
     */
    fun <T : Module> getModule(type: ModuleType<T>): T

    /**
     * Gibt den internen [PermissionHandler] zurück
     * @return Der Handler
     */
    val permissionHandler: PermissionHandler

    /**
     * Returns whether a player is nicked
     * @see NickModule.isPlayerNicked
     */
    fun isPlayerNicked(player: Player): Boolean

    /**
     * Returns the players nickname or its normal name when not nicked.
     * This method should be used for name callouts in messages etc.
     * @see NickModule.getNickname
     */
    fun getNickname(player: Player): Component
}
