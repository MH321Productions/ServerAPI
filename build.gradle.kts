import java.time.LocalDate

plugins {
    kotlin("jvm") version "2.4.21"
    alias(libs.plugins.shadow)

    alias(libs.plugins.dokka)
    //alias(libs.plugins.dokka.javadoc)

    `maven-publish`
    signing
}

group = "io.github.MH321Productions"
version = "0.1.0"

kotlin {
    jvmToolchain(25)
    target {
        withSourcesJar(true)
    }
}

dokka {
    dokkaSourceSets.main {
        includes.from(
            fileTree("docs") {
                include("**/*.md")
            }
        )
        suppressAnnotatedWith.set(listOf("io.github.mh321productions.serverapi.util.annotations.DoNotDocument"))

        sourceLink {
            localDirectory.set(file("src/main/kotlin"))
            remoteUrl("https://github.com/MH321Productions/ServerAPI/blob/main/src/main/kotlin")
            remoteLineSuffix.set("#L")
        }

        externalDocumentationLinks.register("Paper-Api") {
            val rawVersion = libs.versions.paper.get()
            val versionRegex = """(\d+\.\d+)\.build""".toRegex()
            val version = versionRegex.find(rawVersion)!!.groupValues[1]

            url("https://jd.papermc.io/paper/$version/")
            packageListUrl("https://jd.papermc.io/paper/$version/element-list")
        }
    }

    dokkaPublications.html {
        //moduleName = "PixelGames ServerAPI"
    }

    pluginsConfiguration.html {
        footerMessage.set("© ${getCopyrightYears()} 321Productions")
    }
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

    register<Jar>("dokkaHtmlJar") {
        description = "A HTML Documentation JAR containing Dokka HTML"
        from(dokkaGeneratePublicationHtml.flatMap { it.outputDirectory })
        archiveClassifier.set("javadoc")
    }

//    register<Jar>("dokkaJavadocJar") {
//        description = "A Javadoc JAR containing Dokka Javadoc"
//        from(dokkaGeneratePublicationJavadoc.flatMap { it.outputDirectory })
//        archiveClassifier.set("javadoc")
//    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = project.group.toString()
            artifactId = project.name
            version = project.version.toString()

            from(components["kotlin"])

            artifact(tasks.named("dokkaHtmlJar"))
            artifact(tasks.named("kotlinSourcesJar"))

            pom {
                name = "PixelGames Server API"
                description = "The server API plugin of the PixelGames Server"
                url = "https://github.com/MH321Productions/ServerAPI"
                inceptionYear = "2023"

                licenses {
                    license {
                        name = "GNU Affero General Public License, Version 3"
                        url = "https://www.gnu.org/licenses/agpl-3.0.en.html"
                    }
                }

                scm {
                    connection = "scm:git:git://github.com/MH321Productions/ServerAPI.git"
                    url = "https://github.com/MH321Productions/ServerAPI"
                }
            }
        }
    }
}

fun getCopyrightYears(): String {
    val beginYear = 2023
    val currentYear = LocalDate.now().year
    return if (currentYear == beginYear) currentYear.toString() else "$beginYear - $currentYear"
}