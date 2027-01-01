plugins {
    id("foodies.android.application")
    id("foodies.coverage")
    id("foodies.compose")
}

android {
    namespace = "foodies.app"
    defaultConfig {
        applicationId = "io.github.huginkenningar.foodies"
        versionCode = 1
        versionName = "0.1.0"
    }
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
}
