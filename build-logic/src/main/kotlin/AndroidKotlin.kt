import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

fun Project.configureAndroidKotlin() {
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
        compilerOptions.allWarningsAsErrors.set(true)
    }
    dependencies {
        add("testImplementation", catalog.library("kotlin-test"))
        add("testImplementation", catalog.library("coroutines-test"))
        add("testImplementation", catalog.library("robolectric"))
        add("testImplementation", catalog.library("androidx-test-core"))
    }
}
