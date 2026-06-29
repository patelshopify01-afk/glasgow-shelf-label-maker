pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        // Local SUNMI SDK AAR/JAR drop-in folder (optional). See app/libs/README.md.
        flatDir { dirs("app/libs") }
        // Uncomment to pull the SUNMI printer SDK from JitPack instead of a local AAR:
        // maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "RetailLabelPrinter"
include(":app")
