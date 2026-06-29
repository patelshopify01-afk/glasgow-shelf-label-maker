// Top-level build file. Plugin versions are declared here once and applied
// (without versions) in app/build.gradle.kts.
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false
    // The Compose compiler is a Kotlin plugin from Kotlin 2.0+ (matches the Kotlin version).
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
    // KSP version is pinned to the Kotlin version: <kotlin>-<ksp>.
    id("com.google.devtools.ksp") version "2.0.20-1.0.25" apply false
}
