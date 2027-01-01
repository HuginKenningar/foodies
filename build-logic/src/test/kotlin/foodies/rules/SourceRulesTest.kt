package foodies.rules

import kotlin.test.Test
import kotlin.test.assertEquals

class SourceRulesTest {
    private fun rulesBroken(path: String, text: String) = checkSource(SourceFile(path, text)).map { it.rule }

    @Test
    fun `accepts clean code`() {
        assertEquals(emptyList(), rulesBroken("domain/src/main/kotlin/A.kt", "val name = \"food_id\"\n"))
    }

    @Test
    fun `rejects comments in Kotlin and XML`() {
        assertEquals(listOf(Rule.COMMENT), rulesBroken("domain/src/main/kotlin/A.kt", "// note\n"))
        assertEquals(listOf(Rule.COMMENT), rulesBroken("app/src/main/res/values/a.xml", "<a><!-- note --></a>"))
    }

    @Test
    fun `rejects comments in workflows and version catalogs`() {
        assertEquals(listOf(Rule.COMMENT), rulesBroken(".github/workflows/a.yml", "on: push\n  # note\n"))
        assertEquals(emptyList(), rulesBroken(".github/workflows/a.yml", "run: echo \"#1\"\n"))
        assertEquals(listOf(Rule.COMMENT), rulesBroken("gradle/a.toml", "a = 1 # note\n"))
    }

    @Test
    fun `accepts 200 lines and rejects 201`() {
        assertEquals(emptyList(), rulesBroken("domain/src/main/kotlin/A.kt", "val a = 1\n".repeat(200)))
        assertEquals(listOf(Rule.LENGTH), rulesBroken("domain/src/main/kotlin/A.kt", "val a = 1\n".repeat(201)))
    }

    @Test
    fun `rejects Spanish text in main code`() {
        val path = "app/src/main/kotlin/A.kt"
        assertEquals(listOf(Rule.SPANISH_TEXT), rulesBroken(path, "val a = \"Añadir\""))
        assertEquals(listOf(Rule.SPANISH_TEXT), rulesBroken(path, "val a = \"Guardar los cambios\""))
    }

    @Test
    fun `accepts Spanish text in tests`() {
        assertEquals(emptyList(), rulesBroken("domain/src/test/kotlin/A.kt", "val a = \"Plátano\""))
    }

    @Test
    fun `rejects Android in pure modules`() {
        val source = "import android.content.Context\n"
        assertEquals(listOf(Rule.FORBIDDEN_IMPORT), rulesBroken("domain/src/main/kotlin/A.kt", source))
        assertEquals(listOf(Rule.FORBIDDEN_IMPORT), rulesBroken("presentation/src/main/kotlin/A.kt", source))
        assertEquals(emptyList(), rulesBroken("app/src/main/kotlin/A.kt", source))
    }

    @Test
    fun `accepts view models only in presentation`() {
        val source = "import androidx.lifecycle.ViewModel\n"
        assertEquals(emptyList(), rulesBroken("presentation/src/main/kotlin/A.kt", source))
        assertEquals(listOf(Rule.FORBIDDEN_IMPORT), rulesBroken("domain/src/main/kotlin/A.kt", source))
    }

    @Test
    fun `rejects network use outside sync and products`() {
        val source = "import java.net.Socket\n"
        assertEquals(emptyList(), rulesBroken("data/src/main/kotlin/foodies/data/sync/A.kt", source))
        assertEquals(emptyList(), rulesBroken("data/src/main/kotlin/foodies/data/products/A.kt", source))
        assertEquals(
            listOf(Rule.FORBIDDEN_IMPORT),
            rulesBroken("data/src/main/kotlin/foodies/data/backup/A.kt", source),
        )
        assertEquals(emptyList(), rulesBroken("app/src/main/kotlin/A.kt", "import android.net.Uri\n"))
    }

    @Test
    fun `rejects dependencies against the module direction`() {
        val breaks = "dependencies {\n    implementation(project(\":data\"))\n}\n"
        assertEquals(listOf(Rule.MODULE_DEPENDENCY), rulesBroken("domain/build.gradle.kts", breaks))
        assertEquals(listOf(Rule.MODULE_DEPENDENCY), rulesBroken("presentation/build.gradle.kts", breaks))
        assertEquals(emptyList(), rulesBroken("app/build.gradle.kts", breaks))
    }

    @Test
    fun `reports the file and line of a violation`() {
        val violation = checkSource(SourceFile("domain/A.kt", "val a = 1\n// b")).single()
        assertEquals("domain/A.kt:2: COMMENT", violation.toString())
    }
}
