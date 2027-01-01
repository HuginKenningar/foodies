import info.solidsoft.gradle.pitest.PitestPluginExtension

plugins {
    id("foodies.kotlin")
    id("info.solidsoft.pitest")
}

dependencies {
    "pitest"("foodies.build:mutation-filter")
}

configure<PitestPluginExtension> {
    pitestVersion = catalog.version("pitest")
    targetClasses = setOf("foodies.${project.name}.*")
    threads = Runtime.getRuntime().availableProcessors()
    mutationThreshold = 90
    outputFormats = setOf("HTML", "XML")
    timestampedReports = false
    failWhenNoMutations = false
    avoidCallsTo = setOf("kotlin.jvm.internal", "kotlin.ResultKt", "kotlinx.coroutines")
}
