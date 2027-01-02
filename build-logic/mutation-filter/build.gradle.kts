import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm")
}

group = "foodies.build"

kotlin.compilerOptions.jvmTarget = JvmTarget.JVM_17

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    compileOnly(libs.pitest.entry)
    testImplementation(libs.pitest.entry)
    testImplementation(kotlin("test-junit"))
}
