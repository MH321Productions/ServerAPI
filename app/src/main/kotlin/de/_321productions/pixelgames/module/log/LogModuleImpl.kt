package de._321productions.pixelgames.module.log

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.module.AbstractModule
import de._321productions.pixelgames.module.ModuleType
import java.io.IOException

class LogModuleImpl(main: Main, api: ApiImpl) : AbstractModule(ModuleType.Logging, main, api), LogModule {

    private val managers = mutableListOf<LogManager>()

    override fun initIntern() = true

    override fun stopIntern() = managers.forEach { it.stop() }

    override fun registerSubPlugin(sub: SubPlugin, func: () -> Unit) = try {
        val wrapper = LogManager(main, sub)
        managers.add(wrapper)
        registerIntern(sub, func)
    } catch (_: IOException) {
        false
    }

    override fun unregisterSubPlugin(sub: SubPlugin) {
        if (isSubPluginLoaded(sub)) {
            val manager = getManager(sub)
            if (manager != null) { //Sollte nicht passieren, aber sicher ist sicher
                manager.stop()
                managers.remove(manager)
                unregisterIntern(sub)
            }
        }
    }

    override fun isSubPluginLoaded(sub: SubPlugin): Boolean {
        return super.isSubPluginLoaded(sub) && getManager(sub) != null
    }

    private fun getManager(sub: SubPlugin) = managers.firstOrNull { it.sub == sub }
}