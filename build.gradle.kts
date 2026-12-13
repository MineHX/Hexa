import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins {
    id("io.papermc.paperweight.patcher") version "2.0.0-beta.18"
}

paperweight {
    upstreams.register("purpur") {
        repo = github("PurpurMC", "Purpur")
        ref = providers.gradleProperty("purpurRef")

        patchFile {
            path = "purpur-server/build.gradle.kts"
            outputFile = file("hexa-server/build.gradle.kts")
            patchFile = file("hexa-server/build.gradle.kts.patch")
        }
        patchFile {
            path = "purpur-api/build.gradle.kts"
            outputFile = file("hexa-api/build.gradle.kts")
            patchFile = file("hexa-api/build.gradle.kts.patch")
        }
        patchRepo("paperApi") {
            upstreamPath = "paper-api"
            patchesDir = file("hexa-api/paper-patches")
            outputDir = file("upstream/paper/paper-api")
        }
        patchDir("purpurApi") {
            upstreamPath = "purpur-api"
            excludes = listOf("build.gradle.kts", "build.gradle.kts.patch", "paper-patches")
            patchesDir = file("hexa-api/purpur-patches")
            outputDir = file("upstream/purpur/purpur-api")
        }
    }
}

val paperMavenPublicUrl = "https://repo.papermc.io/repository/maven-public/"

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "maven-publish")

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }

    repositories {
        mavenCentral()
        maven(paperMavenPublicUrl)
    }

    tasks.withType<AbstractArchiveTask>().configureEach {
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }
    tasks.withType<JavaCompile> {
        options.encoding = Charsets.UTF_8.name()
        options.release = 21
        options.isFork = true
    }
    tasks.withType<Javadoc> {
        options.encoding = Charsets.UTF_8.name()
    }
    tasks.withType<ProcessResources> {
        filteringCharset = Charsets.UTF_8.name()
    }
    tasks.withType<Test> {
        testLogging {
            showStackTraces = true
            exceptionFormat = TestExceptionFormat.FULL
            events(TestLogEvent.STANDARD_OUT)
        }
    }

    extensions.configure<PublishingExtension> {
        repositories {
            // A Maven repository in a folder. CI publishes the API here and serves it with GitHub Pages:
            // ./gradlew :hexa-api:publishAllPublicationsToPagesRepository
            maven(rootProject.layout.buildDirectory.dir("maven-repo")) {
                name = "pages"
            }
            maven("https://maven.minehx.com/snapshots") {
                name = "hexa"

                isAllowInsecureProtocol = true

                credentials {
                    username = (project.findProperty("hexaRepoUser") ?: System.getenv("REPO_USERNAME") ?: "").toString()
                    password = (project.findProperty("hexaRepoPassword") ?: System.getenv("REPO_PASSWORD") ?: "").toString()
                }
            }
        }
    }
}
