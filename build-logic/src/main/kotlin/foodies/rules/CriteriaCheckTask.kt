package foodies.rules

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

abstract class CriteriaCheckTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val spec: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val manual: RegularFileProperty

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val tests: ConfigurableFileCollection

    @get:Input
    abstract val complete: Property<Boolean>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        val sources = tests.files.map { it.readText() }
        val result = compareCriteria(spec.get().asFile.readText(), sources, manual.get().asFile.readText())
        val missing = "Criteria without a test (${result.missing.size}): ${result.missing.joinToString()}"
        report.get().asFile.writeText(missing)
        if (result.unknown.isNotEmpty()) throw GradleException("Unknown criteria in tests: ${result.unknown}")
        if (result.missing.isEmpty()) return
        if (complete.get()) throw GradleException(missing)
        logger.warn(missing)
    }
}
