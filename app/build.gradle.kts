import java.time.LocalDate

plugins {
    kotlin("jvm") version "2.4.21"
    alias(libs.plugins.shadow)
}

group = "de.321productions.pixelgames"
version = "0.1.0"

kotlin {
    jvmToolchain(25)
}

repositories {
    mavenCentral()

    maven("https://repo.papermc.io/repository/maven-public/") //Paper Repo
    maven("https://repo.codemc.io/repository/creatorfromhell") //Vault Unlocked Repo
}

dependencies {
    testImplementation(kotlin("test"))
    testImplementation("com.google.code.gson:gson:2.10")

    implementation(libs.kotlinx.coroutines)

    compileOnly(libs.api.paper)
    compileOnly(libs.api.vault)
    compileOnly(libs.api.luckperms)
    compileOnly(libs.api.protocollib)
}

tasks {
    processResources {
        expand(
            "version" to project.version
        )

        filteringCharset = "UTF-8"
    }

    test {
        useJUnitPlatform()
    }

    shadowJar {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
}

fun getCopyrightYears(): String {
    val beginYear = 2023
    val currentYear = LocalDate.now().year
    return if (currentYear == beginYear) currentYear.toString() else "$beginYear - $currentYear"
}