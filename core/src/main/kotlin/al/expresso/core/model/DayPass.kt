@file:UseSerializers(LocalDateTimeSerializer::class)

package al.expresso.core.model

import al.expresso.core.util.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDateTime

@Serializable
@SerialName("day")
class DayPass(
    override val code: String,
    override val lineId: String,
    override val lineName: String,
    override val transportType: TransportType,
    override val priceLek: Int,
    override val purchasedAt: LocalDateTime,
    override var firstScanAt: LocalDateTime? = null,
) : Pass() {

    override val kind: PassKind get() = PassKind.DAY

    override fun validate(now: LocalDateTime): ValidationResult {
        val end = validUntil()
        return when {
            end == null -> ValidationResult.Accepted("Day pass activated. Valid for the next $VALID_HOURS hours.")
            now.isBefore(end) -> ValidationResult.Accepted("Day pass valid until ${end.toLocalDate()} ${end.toLocalTime().withNano(0)}.")
            else -> ValidationResult.Rejected("Day pass expired on ${end.toLocalDate()} at ${end.toLocalTime().withNano(0)}.")
        }
    }

    override fun validUntil(): LocalDateTime? = firstScanAt?.plusHours(VALID_HOURS)

    companion object {
        const val VALID_HOURS = 24L
    }
}
