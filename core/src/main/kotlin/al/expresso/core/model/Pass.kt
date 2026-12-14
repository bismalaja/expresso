package al.expresso.core.model

import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
sealed class Pass {
    abstract val code: String
    abstract val lineId: String
    abstract val lineName: String
    abstract val transportType: TransportType
    abstract val priceLek: Int
    abstract val purchasedAt: LocalDateTime

    abstract var firstScanAt: LocalDateTime?

    abstract val kind: PassKind

    abstract fun validate(now: LocalDateTime): ValidationResult

    abstract fun validUntil(): LocalDateTime?

    open fun onScanned(now: LocalDateTime) {
        if (firstScanAt == null) firstScanAt = now
    }

    fun isExpired(now: LocalDateTime): Boolean = !validate(now).isAccepted
}
