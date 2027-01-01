plugins {
    id("foodies.kotlin")
    id("foodies.coverage")
    id("foodies.mutation")
}

dependencies {
    api(project(":domain"))
    api(libs.lifecycle.viewmodel)
}
