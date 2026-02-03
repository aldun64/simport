import kotlin.math.sqrt
import kotlin.time.Instant

data class ConfidenceInterval(
    val mean: Double,
    val stdDev: Double,
    val marginOfError: Double,
    val lowerBound: Double,
    val upperBound: Double,
    val confidenceLevel: Double,
)

/**
 * Given a processed stream of data, provides the expected statistics obtainable from this data.
 *
 * Assumes samples are taken at a fixed interval
 */
class TimeWeightedData(val data: List<Pair<Instant, Int>>) {
    private val count = data.size
    private val values = data.map { it.second }

    val mean = values.average()

    /** Returns a time weighted stddev of the provided data */
    val stddev =
        sqrt(
            if (count > 1) {
                values.fold(0.0) { acc, value -> acc + (value - mean) * (value - mean) } / (count - 1)
            } else 0.0
        )

    /** Returns confidence interval extracted from the provided data */
    fun confidenceInterval(confidenceLevel: Double = 0.95): ConfidenceInterval {
        // Z-scores for common confidence levels
        val zScores = mapOf(0.90 to 1.645, 0.95 to 1.96, 0.99 to 2.576)

        // Use t-distribution for small samples (<30)
        val criticalValue =
            if (count < 30) {
                // Simplified: for 95% CI with small n, use t-distribution approximation
                when (confidenceLevel) {
                    0.90 -> 1.699
                    0.95 -> 2.045
                    0.99 -> 2.756
                    else -> zScores[confidenceLevel] ?: 1.96
                }
            } else {
                zScores[confidenceLevel] ?: 1.96
            }

        // Calculate margin of error
        val marginOfError = criticalValue * (stddev / sqrt(count.toDouble()))

        return ConfidenceInterval(
            mean = mean,
            stdDev = stddev,
            marginOfError = marginOfError,
            lowerBound = mean - marginOfError,
            upperBound = mean + marginOfError,
            confidenceLevel = confidenceLevel,
        )
    }
}
