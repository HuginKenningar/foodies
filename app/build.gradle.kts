plugins {
    id("foodies.android.application")
    id("foodies.coverage")
    id("foodies.compose")
}

android {
    namespace = "foodies.app"
    defaultConfig {
        applicationId = "io.github.huginkenningar.foodies"
        versionCode = 7
        versionName = "0.1.0"
        ndk.abiFilters += listOf("arm64-v8a", "armeabi-v7a")
    }
    packaging.jniLibs.useLegacyPackaging = true
    sourceSets.getByName("test").kotlin.directories.add(rootDir.resolve("data/src/sharedTest/kotlin").path)
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":presentation"))
    implementation(project(":data"))
    implementation(project(":designsystem"))
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.navigation3)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)
    implementation(libs.zxing)
}
