pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "FORMA"
include(":app")
include(":prototype-core")
include(":prototype-android")

// Raise vulnerable transitive build-tool dependencies without downgrading any requested version.
// These constraints apply to project configurations and buildscript classpaths, including
// Android Gradle Plugin's androidLintTool configuration.
val formaFixedDependencyVersions = mapOf(
    // Bouncy Castle advisories GHSA-wg6q-6289-32hp, GHSA-cggx-vw4r-j93f,
    // GHSA-qp49-qgx5-5m26 and GHSA-9pwp-9qqc-pr26; keep modules aligned.
    "org.bouncycastle:bcprov-jdk18on" to "1.87",
    "org.bouncycastle:bcpkix-jdk18on" to "1.87",
    "org.bouncycastle:bcutil-jdk18on" to "1.87",
    // Guava GHSA-xxph-c9ww-hj94 and related advisories.
    "com.google.guava:guava" to "33.8.0-jre",
    // Apache Commons Lang GHSA-j288-q9x7-2f5v.
    "org.apache.commons:commons-lang3" to "3.22.0",
    // Apache HttpClient GHSA-7r82-7xv7-xcpj.
    "org.apache.httpcomponents:httpclient" to "4.5.14",
    // JDOM2 GHSA-2363-cqg2-863c.
    "org.jdom:jdom2" to "2.0.6.1",
    // jose4j GHSA-3677-xxcr-wjqv.
    "org.bitbucket.b_c:jose4j" to "0.9.7",
)

fun formaIsOlderVersion(requestedVersion: String, fixedVersion: String): Boolean {
    fun numericParts(version: String) =
        version.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }

    val requestedParts = numericParts(requestedVersion)
    val fixedParts = numericParts(fixedVersion)
    for (index in 0 until maxOf(requestedParts.size, fixedParts.size)) {
        val difference = requestedParts.getOrElse(index) { 0 } - fixedParts.getOrElse(index) { 0 }
        if (difference != 0) return difference < 0
    }
    return false
}

val formaRaiseVulnerableDependencies = Action<DependencyResolveDetails> {
    val fixedVersion = formaFixedDependencyVersions["${requested.group}:${requested.name}"]
        ?: return@Action
    val requestedVersion = requested.version ?: return@Action
    if (formaIsOlderVersion(requestedVersion, fixedVersion)) {
        val selectedVersion = if (requestedVersion.endsWith("-android")) {
            fixedVersion.replace("-jre", "-android")
        } else {
            fixedVersion
        }
        useVersion(selectedVersion)
        because("Raise vulnerable transitive dependency from $requestedVersion to $selectedVersion.")
    }
}

gradle.beforeProject {
    buildscript.configurations.configureEach {
        resolutionStrategy.eachDependency(formaRaiseVulnerableDependencies)
    }
    configurations.configureEach {
        resolutionStrategy.eachDependency(formaRaiseVulnerableDependencies)
    }
}

