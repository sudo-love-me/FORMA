plugins { id("java-library") }

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(17)) }
}

val verifyPrototypeCore by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Runs dependency-free security regression checks for the isolated AI prototype core."
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("org.forma.prototype.BoundedModelStagerSelfTest")
}

val verifyGgufMetadata by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Runs bounded GGUF metadata parser regression checks."
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("org.forma.prototype.GgufMetadataReaderSelfTest")
}

val verifyDeviceClockContext by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Runs deterministic device-local date/time context regression checks."
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("org.forma.prototype.DeviceClockContextSelfTest")
}
