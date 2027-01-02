import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmDefaultMode
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

private const val CENTRAL_MIRROR = "https://maven-central.storage-download.googleapis.com/maven2"

fun Project.configureAndroidKotlin() {
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
        compilerOptions.allWarningsAsErrors.set(true)
        compilerOptions.jvmDefault.set(JvmDefaultMode.NO_COMPATIBILITY)
    }
    tasks.withType<Test>().configureEach {
        systemProperty("robolectric.dependency.repo.id", "google-mirror")
        systemProperty("robolectric.dependency.repo.url", CENTRAL_MIRROR)
    }
    dependencies {
        add("testImplementation", catalog.library("kotlin-test"))
        add("testImplementation", catalog.library("coroutines-test"))
        add("testImplementation", catalog.library("robolectric"))
        add("testImplementation", catalog.library("androidx-test-core"))
    }
}
