plugins {
    id("com.android.library")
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
    }
    testOptions.unitTests.isIncludeAndroidResources = true
}

configureAndroidKotlin()
runNativeLibrariesOnDevelopmentMachine()
