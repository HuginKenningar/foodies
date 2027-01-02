import org.gradle.api.Project

fun Project.runNativeLibrariesOnDevelopmentMachine() {
    val version = catalog.version("sqlite")
    val onnxruntime = catalog.version("onnxruntime")
    configurations.configureEach {
        if (name.endsWith("UnitTestRuntimeClasspath")) {
            resolutionStrategy.dependencySubstitution {
                substitute(module("androidx.sqlite:sqlite-bundled"))
                    .using(module("androidx.sqlite:sqlite-bundled-jvm:$version"))
                substitute(module("androidx.sqlite:sqlite-bundled-android"))
                    .using(module("androidx.sqlite:sqlite-bundled-jvm:$version"))
                substitute(module("com.microsoft.onnxruntime:onnxruntime-android"))
                    .using(module("com.microsoft.onnxruntime:onnxruntime:$onnxruntime"))
            }
        }
    }
}
