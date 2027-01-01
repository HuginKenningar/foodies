plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

dependencies {
    val bom = platform(catalog.library("compose-bom"))
    "implementation"(bom)
    "implementation"(catalog.library("compose-ui"))
    "implementation"(catalog.library("compose-foundation"))
    "implementation"(catalog.library("compose-material3"))
    "testImplementation"(bom)
    "testImplementation"(catalog.library("compose-ui-test-junit4"))
    "debugImplementation"(catalog.library("compose-ui-test-manifest"))
}
