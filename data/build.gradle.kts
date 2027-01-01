plugins {
    id("foodies.android.library")
    id("foodies.coverage")
    id("foodies.room")
}

android {
    namespace = "foodies.data"
    sourceSets.getByName("main").assets.directories.add(rootDir.resolve("catalog").path)
}

dependencies {
    implementation(project(":domain"))
}
