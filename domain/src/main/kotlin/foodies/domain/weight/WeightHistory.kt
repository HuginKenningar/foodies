package foodies.domain.weight

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

private const val SUSPICIOUS_PERCENT = 5
private const val RECENT_DAYS = 7
private const val PERCENT = 100

data class WeightEntry(val date: LocalDate, val weight: Weight)

data class WeightHistory(val entries: List<WeightEntry> = emptyList()) {
    val latest: WeightEntry? get() = entries.maxByOrNull { it.date }

    fun on(date: LocalDate): WeightEntry? = entries.find { it.date == date }

    fun latestUntil(date: LocalDate): WeightEntry? = entries.filter { it.date <= date }.maxByOrNull { it.date }

    fun isSuspicious(entry: WeightEntry): Boolean {
        val previous = latestUntil(entry.date.minusDays(1)) ?: return false
        val difference = abs(entry.weight.grams - previous.weight.grams).toLong()
        return ChronoUnit.DAYS.between(previous.date, entry.date) < RECENT_DAYS &&
            difference * PERCENT > previous.weight.grams.toLong() * SUSPICIOUS_PERCENT
    }
}
