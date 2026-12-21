package de._321productions.pixelgames.module

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.SubPlugin

abstract class AbstractModule(override val type: ModuleType<out Module>, protected val main: Main, protected val api: ApiImpl) : Module {

    override var initialized = false
        protected set

    protected val loadedSubPlugins = mutableMapOf<SubPlugin, () -> Unit>()
    protected val log = main.logger

    fun init(): Boolean {
        //Initialisieren
        log.info(String.format(startFormat, type.name))

        initialized = initIntern()
        if (initialized) log.info(String.format(startFormatSuccess, type.name))
        else log.severe(String.format(startFormatFailure, type.name))

        return initialized
    }

    /**
     * Entlädt das Modul in folgender Reihenfolge:
     *
     *  1. Alle registrierten Sub-Plugins werden benachrichtigt,
     * dass das Modul entladen wird (siehe [registerIntern])
     *  2. Die interne [stopIntern] Stoppfunktion wird aufgerufen,
     * um das Modul artgerecht zu entladen
     *  3. Alle geladenen Sub-Plugins werden entfernt (erst hier,
     * damit das Modul noch mit den Sub-Plugins interagieren kann)
     *
     */
    fun stop() {
        log.info(String.format(stopFormat, type.name))

        for (func in loadedSubPlugins.values) func()
        stopIntern()
        loadedSubPlugins.clear()

        log.info(String.format(stopFormatSuccess, type.name))
    }

    /**
     * Fügt das Sub-Plugin intern zur Liste der geladenen Sub-Plugins hinzu.
     * @param sub Das Sub-Plugin
     * @param func Die Stoppfunktion
     * @return Ob das Hinzufügen erfolgreich war
     */
    protected fun registerIntern(sub: SubPlugin, func: () -> Unit): Boolean {
        loadedSubPlugins[sub] = func
        api.addSub(sub)

        return true
    }

    /**
     * Removes the sub-plugin from the internal list.
     * @param sub The sub-plugin
     */
    protected fun unregisterIntern(sub: SubPlugin) {
        if (loadedSubPlugins.containsKey(sub)) {
            loadedSubPlugins.remove(sub)
            api.removeSub(sub)
        }
    }

    /**
     * Gibt zurück, ob ein Sub-Plugin im Modul registriert ist. Diese Methode kann von Subklassen erweitert werden.
     * @param sub Das abzufragende Sub-Plugin
     * @return Ob das Plugin registriert ist
     */
    open fun isSubPluginLoaded(sub: SubPlugin): Boolean {
        return loadedSubPlugins.containsKey(sub)
    }

    /**
     * Internes initialisieren des Moduls
     */
    protected abstract fun initIntern(): Boolean

    /**
     * Interne Stoppfunktion des Moduls (siehe [stop])
     */
    protected abstract fun stopIntern()

    companion object {
        private const val startFormat = "Lade %s-Modul"
        private const val startFormatSuccess = "%s-Modul erfolgreich geladen"
        private const val startFormatFailure = "%s-Modul konnte nicht geladen werden"
        private const val stopFormat = "Stoppe %s-Modul"
        private const val stopFormatSuccess = "%s-Modul erfolgreich gestoppt"
    }
}