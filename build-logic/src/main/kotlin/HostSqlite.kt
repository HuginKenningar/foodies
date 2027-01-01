import org.gradle.api.Project

fun Project.runSqliteOnDevelopmentMachine() {
    val version = catalog.version("sqlite")
    configurations.configureEach {
        if (name.endsWith("UnitTestRuntimeClasspath")) {
            resolutionStrategy.dependencySubstitution {
                substitute(module("androidx.sqlite:sqlite-bundled"))
                    .using(module("androidx.sqlite:sqlite-bundled-jvm:$version"))
                substitute(module("androidx.sqlite:sqlite-bundled-android"))
                    .using(module("androidx.sqlite:sqlite-bundled-jvm:$version"))
            }
        }
    }
}
