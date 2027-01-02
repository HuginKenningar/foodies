package foodies.rules

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

abstract class RulesCheckTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @get:Internal
    abstract val root: DirectoryProperty

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        val base = root.get().asFile
        val violations = sources.files.sorted()
            .map { SourceFile(it.relativeTo(base).invariantSeparatorsPath, it.readText()) }
            .flatMap(::checkSource)
        report.get().asFile.writeText(violations.joinToString("\n"))
        if (violations.isNotEmpty()) throw GradleException(violations.joinToString("\n", "Broken rules:\n"))
    }
}
