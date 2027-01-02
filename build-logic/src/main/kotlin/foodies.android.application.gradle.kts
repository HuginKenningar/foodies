import com.android.build.api.artifact.SingleArtifact
import foodies.rules.PackageCheckTask
import org.gradle.api.artifacts.result.ResolvedDependencyResult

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
    signingConfigs {
        providers.environmentVariable("FOODIES_KEYSTORE").orNull?.let { keystore ->
            create("release") {
                storeFile = file(keystore)
                storePassword = providers.environmentVariable("FOODIES_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("FOODIES_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("FOODIES_KEY_PASSWORD").get()
            }
        }
    }
    buildTypes.getByName("release") {
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        signingConfig = signingConfigs.findByName("release")
    }
    dependenciesInfo.includeInApk = false
    testOptions.unitTests.isIncludeAndroidResources = true
}

androidComponents.onVariants(androidComponents.selector().withBuildType("release")) { variant ->
    tasks.register<PackageCheckTask>("packageCheck") {
        group = "verification"
        manifest = variant.artifacts.get(SingleArtifact.MERGED_MANIFEST)
        libraries = variant.runtimeConfiguration.incoming.resolutionResult.rootComponent.map { root ->
            val found = mutableSetOf(root)
            val pending = ArrayDeque(found)
            while (pending.isNotEmpty()) {
                pending.removeFirst().dependencies.filterIsInstance<ResolvedDependencyResult>()
                    .map { it.selected }.filter(found::add).forEach(pending::add)
            }
            found.map { it.id.displayName }.toSet()
        }
        report = layout.buildDirectory.file("reports/package.txt")
    }
}

configureAndroidKotlin()
runNativeLibrariesOnDevelopmentMachine()
