plugins {
    // AGP (https://developer.android.com/build/releases/gradle-plugin)
    id("com.android.application") version "9.5.3" apply false
    id("com.android.library") version "9.5.3" apply false

    // Kotlin (https://kotlinlang.org/docs/releases.html#release-details)
    id("com.google.devtools.ksp") version "2.3.16" apply false

    // Compose (https://developer.android.com/develop/ui/compose/compiler)
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false

    // Serialization (https://github.com/Kotlin/kotlinx.serialization)
    id("org.jetbrains.kotlin.plugin.serialization") version "2.5.0" apply false

    // Room (https://developer.android.com/jetpack/androidx/releases/room3)
    id("androidx.room3") version "3.0.3" apply false

    // Detekt (https://github.com/detekt/detekt#requirements)
    id("dev.detekt") version "2.0.0-alpha.8"
}

// Use detekt in all modules
subprojects {
    apply(plugin = "dev.detekt")
    detekt {
        buildUponDefaultConfig = true
        config.setFrom("${project.rootDir}/detekt.yml")
    }
    dependencies {
        detektPlugins("dev.detekt:detekt-rules-ktlint-wrapper:2.0.0-alpha.8") // ktlint rules
    }
}
