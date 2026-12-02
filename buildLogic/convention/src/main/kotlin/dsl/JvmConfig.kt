package dsl

import org.gradle.api.JavaVersion

/**
 * The JVM level every cream module compiles for. Bump it here so the Kotlin toolchain and the
 * Android `compileOptions` never drift apart.
 */
object JvmConfig {
    /** Passed to `jvmToolchain(...)`. */
    const val ToolchainVersion: Int = 17

    /** Passed to Android `compileOptions` (`sourceCompatibility` / `targetCompatibility`). */
    val CompatibilityVersion: JavaVersion = JavaVersion.VERSION_17
}
