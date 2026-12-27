plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "org.forma.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "org.forma.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// Keep vulnerable transitive build-tool dependencies on patched releases.
// These constraints apply to every app configuration, including Android lint tooling.
configurations.configureEach {
    resolutionStrategy.eachDependency {
        when ("${requested.group}:${requested.name}") {
            "com.google.guava:guava" -> useVersion("33.7.2-android")
            "org.apache.commons:commons-lang3" -> useVersion("3.18.0")
            "org.apache.httpcomponents:httpclient" -> useVersion("4.5.13")
            "org.bouncycastle:bcpkix-jdk18on" -> useVersion("1.85")
            "org.bouncycastle:bcprov-jdk18on" -> useVersion("1.85")
            "org.bouncycastle:bcutil-jdk18on" -> useVersion("1.85")
        }
    }
}

dependencies {
    // Keep the Compose train compatible with the available compile SDK baseline.
    implementation(platform("androidx.compose:compose-bom:2025.12.00"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    // Render bundled Material Symbols SVG artwork locally, without remote assets.
    implementation("com.caverock:androidsvg-aar:1.4")
    // CameraX powers the in-app, multi-page paper document scanner.
    val cameraXVersion = "1.4.2"
    implementation("androidx.camera:camera-camera2:$cameraXVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraXVersion")
    implementation("androidx.camera:camera-view:$cameraXVersion")
    // Local PDF text extraction and page-content editing; Apache License 2.0.
    implementation("com.tom-roush:pdfbox-android:2.0.27.0") {
        // These crypto providers are not used by the local annotation/text-extraction paths.
        // Excluding them avoids pulling in the library's old transitive crypto stack.
        exclude(group = "org.bouncycastle", module = "bcprov-jdk15to18")
        exclude(group = "org.bouncycastle", module = "bcpkix-jdk15to18")
        exclude(group = "org.bouncycastle", module = "bcutil-jdk15to18")
    }

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}

