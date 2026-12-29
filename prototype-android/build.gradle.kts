plugins { id("com.android.application") }

android {
    namespace = "org.forma.prototype.android"
    compileSdk = 36
    defaultConfig {
        applicationId = "org.forma.prototype.android"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-prototype"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies { implementation(project(":prototype-core")) }
