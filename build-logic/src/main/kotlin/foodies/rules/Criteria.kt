package foodies.rules

data class CriteriaReport(val missing: List<String>, val unknown: List<String>)

private val specCriterion = Regex("\\*\\*(AC-\\d+\\.\\d+)\\*\\*")
private val manualCriterion = Regex("\\| `(AC-\\d+\\.\\d+)` \\|")
private val testName = Regex("fun `([^`]+)`")
private val testCriterion = Regex("AC-(\\d+)-(\\d+)")

fun compareCriteria(spec: String, testSources: List<String>, manual: String = ""): CriteriaReport {
    val specified = specCriterion.findAll(spec).map { it.groupValues[1] }.toSortedSet()
    val tested = testSources.flatMap { source -> testName.findAll(source).map { it.groupValues[1] } }
        .flatMap { name -> testCriterion.findAll(name).map { "AC-${it.groupValues[1]}.${it.groupValues[2]}" } }
        .plus(manualCriterion.findAll(manual).map { it.groupValues[1] })
        .toSortedSet()
    return CriteriaReport(missing = (specified - tested).toList(), unknown = (tested - specified).toList())
}
