import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    id("org.jetbrains.kotlinx.kover")
}

val coversBranches = project.name in setOf("domain", "presentation")

kover.reports {
    filters.excludes {
        androidGeneratedClasses()
        annotatedBy("kotlinx.serialization.Serializable")
        classes("*_Impl", "*_Impl$*", "*\$\$serializer", "*ComposableSingletons*")
    }
    verify.rule {
        minBound(100, CoverageUnit.LINE)
        if (coversBranches) minBound(100, CoverageUnit.BRANCH)
    }
}
