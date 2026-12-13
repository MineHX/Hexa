pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

if (!file(".git").exists()) {
    val errorText = """
        
        =====================[ ERROR ]=====================
         The Hexa project directory is not a properly cloned Git repository.
         
         In order to build Hexa from source you must clone
         the Hexa repository using Git, not download a code
         zip from GitHub.
         
         Built Hexa jars are available for download at
         https://minehx.com/releases or https://minehx.com/devbuilds
         
         See https://github.com/MineHX/Hexa/blob/main/CONTRIBUTING.md
         for further information on building and modifying Hexa.
        ===================================================
    """.trimIndent()
    error(errorText)
}

rootProject.name = "hexa"

include("hexa-api")
include("hexa-server")
