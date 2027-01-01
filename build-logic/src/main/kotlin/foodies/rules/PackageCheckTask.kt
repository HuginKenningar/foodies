package foodies.rules

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

abstract class PackageCheckTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val manifest: RegularFileProperty

    @get:Input
    abstract val libraries: SetProperty<String>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        val unexpected = unexpectedPermissions(manifest.get().asFile.readText()) + unexpectedLibraries(libraries.get())
        report.get().asFile.writeText(unexpected.joinToString("\n"))
        if (unexpected.isNotEmpty()) throw GradleException(unexpected.joinToString("\n", "Unexpected in the package:\n"))
    }
}
