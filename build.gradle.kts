buildscript {
    // Lock the resolved plugin/buildscript classpath separately from project dependencies.
    // Gradle writes this state to buildscript-gradle.lockfile.
    configurations.classpath {
        resolutionStrategy.activateDependencyLocking()
    }
}

plugins {
    id("com.android.application") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}

subprojects {
    dependencyLocking {
        lockAllConfigurations()
    }
}
