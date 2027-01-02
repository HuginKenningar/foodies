plugins {
    id("foodies.kotlin")
    id("foodies.coverage")
    id("foodies.mutation")
}

dependencies {
    api(libs.coroutines.core)
}
