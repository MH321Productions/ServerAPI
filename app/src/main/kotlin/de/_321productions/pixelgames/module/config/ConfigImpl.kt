package de._321productions.pixelgames.module.config

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import de._321productions.pixelgames.Main
import de._321productions.pixelgames.api.ServerSubPluginImpl
import de._321productions.pixelgames.api.SubPlugin
import de._321productions.pixelgames.api.server.ServerSubPlugin
import de._321productions.pixelgames.module.config.server.ServerConfig
import java.io.*
import java.util.*
import java.util.logging.Level
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * The abstract wrapper for a configuration file
 */
abstract class ConfigImpl(protected val main: Main, protected val module: ConfigModuleImpl, protected val file: File, private val getDeserializeClass: (ConfigInfo) -> Class<*>) : Config {

    private val entries = mutableMapOf<SubPlugin, Any>()
    private var root = JsonObject()
    private val gson = Gson()

    override val server: ServerConfig
        get() = getEntry(ServerSubPlugin.instance) as ServerConfig

    override fun hasEntry(subPlugin: SubPlugin) = entries.containsKey(subPlugin)

    override fun getEntry(subPlugin: SubPlugin): Any {
        val entry = entries[subPlugin]
        if (entry != null) return entry

        //Try deserializing the json
        val info = module.pluginConfigClasses[subPlugin] ?: throw IllegalStateException("The plugin ${subPlugin.name} is not registered")
        val newEntry =
            if (root.has(info.jsonName)) gson.fromJson(root[info.jsonName].asJsonObject, getDeserializeClass(info))
            else getDeserializeClass(info).getDeclaredConstructor().newInstance()

        entries[subPlugin] = newEntry
        return newEntry
    }

    override fun setEntry(subPlugin: SubPlugin, entry: Any) {
        val info = module.pluginConfigClasses[subPlugin] ?: throw IllegalStateException("The plugin ${subPlugin.name} is not registered")
        require(entry.javaClass == getDeserializeClass(info)) {"The config entry for the plugin ${subPlugin.name} doesn't match the registered class" }
        entries[subPlugin] = entry
    }

    override fun removeEntry(subPlugin: SubPlugin) {
        entries.remove(subPlugin)
    }

    fun loadFromFile() : Boolean {
        if (!file.exists()) {
            root = JsonObject()
            return true
        }

        return try {
            root = JsonParser.parseReader(InputStreamReader(GZIPInputStream(FileInputStream(file)), Charsets.UTF_8)) as JsonObject
            true
        } catch (ex: Exception) {
            when(ex) {
                is IOException -> main.logger.log(Level.SEVERE, "Couldn't load the config file \"${file.absolutePath}\":", ex)
                is JsonParseException -> main.logger.log(Level.SEVERE, "Couldn't parse the config file \"${file.absolutePath}\":", ex)
                else -> main.logger.log(Level.SEVERE, "An error occurred while loading the config file \"${file.absolutePath}\"", ex)
            }
            false
        }
    }

    fun saveToFile() : Boolean {
        return try {
            val jsonEntries = root.asMap()
            val serializedEntries = entries
                .map { [subPlugin, entry] -> Pair(subPlugin.configInfo.jsonName, gson.toJsonTree(entry, getDeserializeClass(subPlugin.configInfo)).asJsonObject) }
                .toMap()

            //Add serialized (and maybe changed) and non-serialized entries to the output json
            val json = JsonObject()
            serializedEntries.forEach { [jsonName, entry] -> json.add(jsonName, entry) }
            jsonEntries
                .filterKeys { !serializedEntries.containsKey(it) }
                .forEach { [jsonName, entry] -> json.add(jsonName, entry) }

            val writer = OutputStreamWriter(GZIPOutputStream(FileOutputStream(file)), Charsets.UTF_8)
            writer.write(gson.toJson(json))
            writer.close()
            true
        } catch (ex: IOException) {
            main.logger.log(Level.SEVERE, "Couldn't save the config file \"${file.absolutePath}\":", ex)
            false
        }
    }
}

/**
 * The wrapper for a player's changeable settings
 */
class PlayerConfig(main: Main, module: ConfigModuleImpl, uuid: UUID) : ConfigImpl(main, module, module.files.getPlayerConfigFile(uuid), { info -> info.configClazz ?: throw IllegalStateException("No config class specified")})

/**
 * The wrapper for a player's statistics, only changeable by plugins
 */
class PlayerStats(main: Main, module: ConfigModuleImpl, uuid: UUID) : ConfigImpl(main, module, module.files.getPlayerStatFile(uuid), { info -> info.statClazz ?: throw IllegalStateException("No stat class specified")})