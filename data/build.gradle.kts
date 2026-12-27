plugins {
    id("com.android.library")
}

android {
    namespace = "cloud.mike.divelog.data"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    // Modules
    implementation(project(":persistence"))
    implementation(project(":bluetooth"))

    // Dependency Injection
    implementation("io.insert-koin:koin-android:4.2.2")

    // Paging
    api("androidx.paging:paging-runtime-ktx:3.5.3")

    // Testing
    testImplementation("junit:junit:4.13.2")
}