package foodies.rules

const val MAX_LINES = 200

enum class Rule { COMMENT, LENGTH, SPANISH_TEXT, FORBIDDEN_IMPORT, MODULE_DEPENDENCY }

data class SourceFile(val path: String, val text: String) {
    val module = path.substringBefore('/')
    val isKotlin = path.endsWith(".kt") || path.endsWith(".kts")
    val isMain = "/src/main/" in path && !path.startsWith("build-logic/")
}

data class Violation(val path: String, val line: Int, val rule: Rule) {
    override fun toString() = "$path:$line: $rule"
}

fun checkSource(file: SourceFile): List<Violation> {
    val broken = if (file.isKotlin) kotlinRules(file) else commentRule(file)
    return (broken + lengthRule(file)).map { (line, rule) -> Violation(file.path, line, rule) }
}

private fun kotlinRules(file: SourceFile): List<Pair<Int, Rule>> {
    val scan = scanKotlin(file.text)
    val comments = scan.commentLines.map { it to Rule.COMMENT }
    val spanish = scan.literals.filter { file.isMain && isSpanish(it.text) }.map { it.line to Rule.SPANISH_TEXT }
    return comments + spanish + importRule(file) + dependencyRule(file)
}

private fun lengthRule(file: SourceFile): List<Pair<Int, Rule>> {
    val lines = file.text.removeSuffix("\n").count { it == '\n' } + 1
    return if (lines > MAX_LINES) listOf(lines to Rule.LENGTH) else emptyList()
}

private fun commentRule(file: SourceFile): List<Pair<Int, Rule>> {
    val pattern = if (file.path.endsWith(".xml")) Regex("<!--") else Regex("(^|\\s)#")
    return file.text.lines().withIndex().filter { pattern.containsMatchIn(it.value) }
        .map { it.index + 1 to Rule.COMMENT }
}

private val spanishLetters = Regex("[áéíóúüñ¿¡]", RegexOption.IGNORE_CASE)
private val spanishWords = Regex("\\b(el|la|los|las|un|una|de|del|que|para|con|sin|por|tu|hoy)\\b", RegexOption.IGNORE_CASE)

private fun isSpanish(text: String) =
    spanishLetters.containsMatchIn(text) || (' ' in text && spanishWords.containsMatchIn(text))

private val networkPackages = listOf("java.net.", "javax.net.", "android.net.", "java.nio.channels.")

private const val FILE_ADDRESS = "android.net.Uri"
private val networkFolders = listOf("/foodies/data/sync/", "/foodies/data/products/")

private fun importRule(file: SourceFile) = file.text.lines().withIndex()
    .filter { it.value.startsWith("import ") && file.isMain }
    .filter { isForbidden(file, it.value.removePrefix("import ")) }
    .map { it.index + 1 to Rule.FORBIDDEN_IMPORT }

private fun isForbidden(file: SourceFile, name: String): Boolean {
    val isAndroid = name.startsWith("android.") || name.startsWith("androidx.")
    val isNetwork = networkPackages.any(name::startsWith) && name != FILE_ADDRESS && networkFolders.none(file.path::contains)
    return isNetwork || when (file.module) {
        "domain" -> isAndroid
        "presentation" -> isAndroid && !name.startsWith("androidx.lifecycle.")
        else -> false
    }
}

private val allowedDependencies = mapOf(
    "domain" to emptySet(),
    "presentation" to setOf("domain"),
    "data" to setOf("domain"),
    "designsystem" to emptySet(),
    "app" to setOf("domain", "presentation", "data", "designsystem"),
)

private val projectDependency = Regex("project\\(\":([a-z-]+)\"\\)")

private fun dependencyRule(file: SourceFile): List<Pair<Int, Rule>> {
    val allowed = allowedDependencies[file.module]
    if (allowed == null || !file.path.endsWith("build.gradle.kts")) return emptyList()
    return file.text.lines().withIndex()
        .filter { line -> projectDependency.findAll(line.value).any { it.groupValues[1] !in allowed } }
        .map { it.index + 1 to Rule.MODULE_DEPENDENCY }
}
