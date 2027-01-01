plugins {
    id("foodies.android.library")
    id("foodies.coverage")
    id("foodies.room")
}

android {
    namespace = "foodies.data"
}

dependencies {
    implementation(project(":domain"))
}
