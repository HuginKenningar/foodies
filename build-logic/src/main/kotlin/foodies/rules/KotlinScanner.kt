package foodies.rules

data class Literal(val line: Int, val text: String)

data class ScanResult(val commentLines: List<Int>, val literals: List<Literal>)

fun scanKotlin(source: String): ScanResult = KotlinScanner(source).scan()

private class KotlinScanner(private val source: String) {
    private val commentLines = mutableListOf<Int>()
    private val literals = mutableListOf<Literal>()
    private var position = 0

    fun scan(): ScanResult {
        scanCode(stopAtBrace = false)
        return ScanResult(commentLines, literals)
    }

    private fun scanCode(stopAtBrace: Boolean) {
        var depth = 0
        while (position < source.length) {
            when {
                at("//") -> skipComment("\n")
                at("/*") -> skipComment("*/")
                at(RAW_QUOTE) -> scanLiteral(RAW_QUOTE)
                at("\"") -> scanLiteral("\"")
                at("'") -> skipCharacter()
                at("{") -> depth++.also { position++ }
                at("}") && stopAtBrace && depth == 0 -> return
                at("}") -> depth--.also { position++ }
                else -> position++
            }
        }
    }

    private fun at(token: String) = source.startsWith(token, position)

    private fun currentLine() = source.substring(0, position).count { it == '\n' } + 1

    private fun skipComment(end: String) {
        commentLines += currentLine()
        val endIndex = source.indexOf(end, position + 2)
        position = if (endIndex < 0) source.length else endIndex + end.length
    }

    private fun skipCharacter() {
        position += if (source.startsWith("\\", position + 1)) 2 else 1
        position = source.indexOf('\'', position + 1).takeIf { it >= 0 }?.plus(1) ?: source.length
    }

    private fun scanLiteral(quote: String) {
        val line = currentLine()
        val text = StringBuilder()
        position += quote.length
        while (position < source.length && !closes(quote)) {
            when {
                at("\${") -> skipTemplate()
                at("\\") && quote != RAW_QUOTE -> position += 2
                else -> text.append(source[position++])
            }
        }
        position += quote.length
        literals += Literal(line, text.toString())
    }

    private fun closes(quote: String) =
        at(quote) && !(quote == RAW_QUOTE && source.startsWith(RAW_QUOTE, position + 1))

    private fun skipTemplate() {
        position += 2
        scanCode(stopAtBrace = true)
        position++
    }

    private companion object {
        const val RAW_QUOTE = "\"\"\""
    }
}
