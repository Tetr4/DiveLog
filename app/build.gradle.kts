import java.time.LocalDate
import java.time.format.DateTimeFormatter

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val versionCodeProp = providers.gradleProperty("version.code").get().toInt()
val versionNameProp = providers.gradleProperty("version.name").get()
val buildTag = System.getenv("GITHUB_RUN_NUMBER") ?: DateTimeFormatter.ISO_LOCAL_DATE.format(LocalDate.now())!!

android {
    namespace = "cloud.mike.divelog"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    signingConfigs {
        create("release") {
            keyAlias = "DiveLogKey"
            keyPassword = System.getenv("SIGNING_PASSWORD") ?: ""
            storeFile = file("../keystore.jks")
            storePassword = System.getenv("SIGNING_PASSWORD") ?: ""
        }
    }

    defaultConfig {
        applicationId = "cloud.mike.divelog"
        minSdk = 26
        targetSdk = 37
        versionCode = versionCodeProp
        versionName = "$versionNameProp+$buildTag"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }

    buildTypes {
        debug {
            // Set to true, if you want to debug code shrinking:
            val shrink = false
            isDebuggable = !shrink
            isMinifyEnabled = shrink
            isShrinkResources = shrink
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
        }
    }

    buildFeatures {
        compose = true
    }

    packaging {
        // Prevent collision if multiple Jar libs have the same license files
        resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    }

    testOptions {
        // Prevent logging (e.g. Log.i) from breaking tests)
        unitTests.isReturnDefaultValues = true
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    // Modules
    implementation(project(":data"))

    // Dependency Injection (https://insert-koin.io/)
    implementation("io.insert-koin:koin-android:4.2.2")
    implementation("io.insert-koin:koin-androidx-compose:4.2.2")

    // ViewModel Scoping (https://github.com/sebaslogen/resaca)
    implementation("io.github.sebaslogen:resaca:5.1.8")

    // AndroidX (https://developer.android.com/jetpack/androidx/versions)
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.navigation3:navigation3-runtime:1.2.2")
    implementation("androidx.navigation3:navigation3-ui:1.2.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-navigation3:2.11.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.13.0")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.paging:paging-compose:3.5.3")

    // Compose (https://developer.android.com/jetpack/compose/bom/bom-mapping)
    implementation(platform("androidx.compose:compose-bom:2026.12.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Map (https://maplibre.org/maplibre-compose/)
    implementation("org.maplibre.compose:maplibre-compose:0.22.0")
    implementation("org.maplibre.compose:maplibre-compose-material3:0.22.0")

    // Material Components for XML theme (https://github.com/material-components/material-components-android)
    implementation("com.google.android.material:material:1.14.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
    testImplementation("org.mockito:mockito-core:5.25.0")
    testImplementation("org.mockito.kotlin:mockito-kotlin:6.4.0")
    testImplementation("androidx.paging:paging-testing:3.5.3")
}
