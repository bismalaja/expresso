package al.expresso.core.taxi

import kotlin.random.Random

enum class TaxiReason { NO_ROUTE, RANDOM, FORCED }

fun interface TaxiFallbackPolicy {
    fun taxiReason(): TaxiReason?
}

class ForcedNextTripPolicy(
    private val isArmed: () -> Boolean,
    private val disarm: () -> Unit,
) : TaxiFallbackPolicy {
    override fun taxiReason(): TaxiReason? {
        if (!isArmed()) return null
        disarm()
        return TaxiReason.FORCED
    }
}

class RandomChancePolicy(
    private val chance: () -> Double,
    private val random: Random = Random.Default,
) : TaxiFallbackPolicy {
    override fun taxiReason(): TaxiReason? = if (random.nextDouble() < chance()) TaxiReason.RANDOM else null
}

class CombinedTaxiPolicy(private vararg val policies: TaxiFallbackPolicy) : TaxiFallbackPolicy {
    override fun taxiReason(): TaxiReason? = policies.firstNotNullOfOrNull { it.taxiReason() }
}
