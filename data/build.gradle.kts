plugins {
    id("foodies.android.library")
    id("foodies.coverage")
    id("foodies.room")
}

android {
    namespace = "foodies.data"
    defaultConfig.consumerProguardFiles("consumer-rules.pro")
    sourceSets.getByName("test").kotlin.directories.add("src/sharedTest/kotlin")
    sourceSets.getByName("main").assets.directories.add(rootDir.resolve("catalog").path)
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.onnxruntime)
}
