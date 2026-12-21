package de._321productions.pixelgames.module.config

import de._321productions.pixelgames.Main
import de._321productions.pixelgames.module.ModuleType
import java.io.File
import java.util.*

class ConfigFilesystem(private val main: Main, private val module: ConfigModule) {

    private lateinit var rootFolder: File
    private lateinit var statsFolder: File
    private lateinit var configFolder: File

    fun init() : Boolean {
        rootFolder = main.filesystem.getModuleFolder(ModuleType.Config)!!
        statsFolder = File(rootFolder, "stats")
        configFolder = File(rootFolder, "config")

        var res = true
        if (!statsFolder.exists() && !statsFolder.mkdir()) res = false
        if (!configFolder.exists() && !configFolder.mkdir()) res = false

        return res
    }

    fun getPlayerConfigFile(uuid: UUID) : File = File(configFolder, "$uuid.json.gz")

    fun getPlayerStatFile(uuid: UUID) : File = File(statsFolder, "$uuid.json.gz")
}