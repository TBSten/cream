plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.vanniktech.mavenPublish)
    id("buildLogic.lint")
}

kotlin {
    explicitApi()
    compilerOptions.allWarningsAsErrors.set(true)
    jvmToolchain(
        libs.versions.jvm
            .get()
            .toInt(),
    )

    compilerOptions.optIn.addAll(
        "com.google.devtools.ksp.KspExperimental",
    )
    compilerOptions.freeCompilerArgs.add("-Xcontext-parameters")
    sourceSets.named("test") {
        languageSettings.optIn("org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi")
    }
}

dependencies {
    implementation(project(":cream-runtime"))
    implementation(libs.kspApi)
    implementation(kotlin("reflect"))
    testImplementation(libs.kotest)
    testImplementation(libs.kotestRunnerJunit5)
    testImplementation(libs.kotestProperty)
    testImplementation(libs.mockk)
    testImplementation(libs.kctforkCore)
    testImplementation(libs.kctforkKsp)
    testImplementation(libs.konsist)
    testImplementation(libs.kotlinPoet)
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    // Each kctfork test runs an in-process Kotlin/KSP compilation whose classloaders accumulate,
    // so the default 512m worker heap is exhausted by the full suite (OutOfMemoryError cascading
    // into unrelated test failures). Give the worker headroom and recycle it periodically.
    maxHeapSize = "2g"
    forkEvery = 25L
    // Allow snapshot regeneration via `-Dcream.snapshot.update=true` on the gradle command line.
    System.getProperty("cream.snapshot.update")?.let {
        systemProperty(
            "cream.snapshot.update",
            it,
        )
    }
}

mavenPublishing {
    publishToMavenCentral()

    if (gradle.startParameter.taskNames.none { it == "publishToMavenLocal" }) {
        signAllPublications()
    }

    coordinates(
        group.toString(),
        "cream-ksp",
        version.toString(),
    )

    pom {
        name = "cream.kt ksp plugin"
        description = "cream.kt is a KSP Plugin that makes it easy to copy across classes."
        inceptionYear = "2025"
        url = "https://github.com/TBSten/cream/"
        licenses {
            license {
                name.set("MIT")
                url.set("https://opensource.org/licenses/MIT")
                distribution.set("https://opensource.org/licenses/MIT")
            }
        }
        developers {
            developer {
                id = "TBSten"
                name = "TBSten"
                url = "https://github.com/TBSten/"
            }
        }
        scm {
            url.set("https://github.com/TBSten/cream/")
            connection.set("scm:git:git://github.com/TBSten/cream/.git")
            developerConnection.set("scm:git:git://github.com/TBSten/cream/.git")
        }
    }
}
