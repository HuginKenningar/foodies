plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.agp)
    implementation(libs.kotlin.gradle)
    implementation(libs.compose.gradle)
    implementation(libs.ksp.gradle)
    implementation(libs.serialization.gradle)
    implementation(libs.kover.gradle)
    implementation(libs.pitest.gradle)
    testImplementation(kotlin("test-junit"))
}
