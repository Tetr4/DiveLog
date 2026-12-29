plugins {
    id("com.android.library")
    id("com.google.devtools.ksp")
    id("androidx.room3")
}

android {
    namespace = "cloud.mike.divelog.persistence"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    room3 {
        schemaDirectory("$projectDir/schemas")
    }

    // Migration tests read the exported schemas as assets
    sourceSets.getByName("test").assets.srcDir("$projectDir/schemas")

    testOptions {
        unitTests {
            // Required by Robolectric (https://robolectric.org/getting-started/)
            isIncludeAndroidResources = true
        }
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    // Dependency Injection
    implementation("io.insert-koin:koin-android:4.2.2")

    // Room (https://developer.android.com/jetpack/androidx/releases/room3)
    val roomVersion = "3.0.3"
    implementation("androidx.room3:room3-runtime:$roomVersion")
    ksp("androidx.room3:room3-compiler:$roomVersion")
    implementation("androidx.room3:room3-paging:$roomVersion")

    // Testing
    testImplementation("androidx.test:core-ktx:1.7.0")
    testImplementation("androidx.test.ext:junit-ktx:1.3.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.room3:room3-testing:$roomVersion")
}