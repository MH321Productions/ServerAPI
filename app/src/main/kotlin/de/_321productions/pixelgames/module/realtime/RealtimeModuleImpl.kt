package de._321productions.pixelgames.module.realtime

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ApiImpl
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.module.AbstractModule
import de._321productions.pixelgames.module.ModuleType
import de._321productions.pixelgames.util.functional.KotlinBukkitRunnable
import org.bukkit.World
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToInt

class RealtimeModuleImpl(plugin: Main, api: ApiImpl) : AbstractModule(ModuleType.Realtime, plugin, api), RealtimeModule {

    private val registeredWorlds = mutableListOf<World>()
    private lateinit var worker: KotlinBukkitRunnable
    private lateinit var tz: ZoneId

    override fun initIntern(): Boolean {
        worker = KotlinBukkitRunnable { setWorldTime() }
        worker.runTaskTimer(main, 0, 20)

        tz = ZoneId.of(main.conf.modules.realtime.tz)

        return true
    }

    override fun stopIntern() {
        worker.cancel()
    }

    override fun registerSubPlugin(sub: SubPlugin, func: () -> Unit) = registerIntern(sub, func)
    override fun unregisterSubPlugin(sub: SubPlugin) = unregisterIntern(sub)

    override fun addWorld(world: World) {
        registeredWorlds.add(world)
    }

    override fun addWorld(worlds: List<World>) {
        registeredWorlds.addAll(worlds)
    }

    override fun removeWorld(world: World) {
        registeredWorlds.remove(world)
    }

    override fun removeWorld(worlds: List<World>) {
        registeredWorlds.removeAll(worlds)
    }

    private fun setWorldTime() {
        if (registeredWorlds.isEmpty()) return

        val t = LocalTime.now(tz)

        //Formel: (Stunden * 1000) - 6000
        val secRaw = t.minute * 60 + t.second
        val seconds = (secRaw / 3.6f).roundToInt()

        val timeRaw = t.hour * 1000 + seconds
        var time = timeRaw - 6000
        if (time < 0) time += 24000

        registeredWorlds.forEach { it.time = time.toLong() }
    }
}
