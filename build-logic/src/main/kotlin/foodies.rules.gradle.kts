import foodies.rules.CriteriaCheckTask
import foodies.rules.RulesCheckTask

val codePatterns = listOf("**/*.kt", "**/*.kts", "**/*.xml", ".github/**/*.yml", "gradle/*.toml")
val ignoredPatterns = listOf("**/build/**", "**/.gradle/**", "**/.kotlin/**", ".claude/**")

tasks.register<RulesCheckTask>("rulesCheck") {
    group = "verification"
    root = layout.projectDirectory
    sources.from(fileTree(layout.projectDirectory) { include(codePatterns).exclude(ignoredPatterns) })
    report = layout.buildDirectory.file("reports/rules.txt")
}

tasks.register<CriteriaCheckTask>("criteriaCheck") {
    group = "verification"
    spec = layout.projectDirectory.file("specs/spec.md")
    manual = layout.projectDirectory.file("specs/manual-test.md")
    tests.from(
        fileTree(layout.projectDirectory) {
            include("*/src/test/**/*.kt", "*/src/androidTest/**/*.kt").exclude("build-logic/**")
        },
    )
    complete = providers.gradleProperty("criteria.complete").map(String::toBoolean).orElse(false)
    report = layout.buildDirectory.file("reports/criteria.txt")
}

tasks.register("coverageCheck") {
    group = "verification"
    dependsOn(listOf("domain", "presentation").map { ":$it:koverVerify" })
    dependsOn(listOf("data", "designsystem", "app").map { ":$it:koverVerifyDebug" })
}

tasks.register("mutationCheck") {
    group = "verification"
    dependsOn(":domain:pitest", ":presentation:pitest")
}
