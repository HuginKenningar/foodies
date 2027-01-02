plugins {
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
}

ksp {
    arg("room.schemaLocation", layout.projectDirectory.dir("schemas").asFile.path)
}

dependencies {
    "implementation"(catalog.library("room3-runtime"))
    "implementation"(catalog.library("sqlite-bundled"))
    "implementation"(catalog.library("serialization-json"))
    "ksp"(catalog.library("room3-compiler"))
    "testImplementation"(catalog.library("room3-testing"))
}
