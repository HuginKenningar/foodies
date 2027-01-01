plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    compileSdk {
        version = release(catalog.version("androidCompileSdk").toInt()) {
            minorApiLevel = catalog.version("androidCompileSdkMinor").toInt()
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    defaultConfig {
        minSdk = catalog.version("androidMinSdk").toInt()
        targetSdk = catalog.version("androidCompileSdk").toInt()
    }
    testOptions.unitTests.isIncludeAndroidResources = true
}

configureAndroidKotlin()
runSqliteOnDevelopmentMachine()
