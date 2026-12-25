import java.time.LocalDate

plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.shadow)
}

group = "de.321productions.pixelgames"
version = File(rootDir, "version.txt").readText().trim()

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
    implementation(project(":api"))

    compileOnly(libs.api.paper)
    compileOnly(libs.api.vault)
    compileOnly(libs.api.luckperms)
    compileOnly(libs.api.protocollib)
}

tasks {
    processResources {
        expand(
            "version" to project.version,
            "copyright" to "© ${getCopyrightYears()} 321Productions"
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