@file:UseSerializers(LocalDateTimeSerializer::class)

package al.expresso.core.model

import al.expresso.core.util.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

@Serializable
@SerialName("monthly")
class MonthlyPass(
    override val code: String,
    override val lineId: String,
    override val lineName: String,
    override val transportType: TransportType,
    override val priceLek: Int,
    override val purchasedAt: LocalDateTime,
    override var firstScanAt: LocalDateTime? = null,
) : Pass() {

    override val kind: PassKind get() = PassKind.MONTHLY

    override fun validate(now: LocalDateTime): ValidationResult {
        val end = validUntil()
        return if (!now.isAfter(end)) {
            ValidationResult.Accepted("Monthly pass valid until ${end.toLocalDate()}.")
        } else {
            ValidationResult.Rejected("Monthly pass expired on ${end.toLocalDate()}.")
        }
    }

    override fun validUntil(): LocalDateTime =
        YearMonth.from(purchasedAt).atEndOfMonth().atTime(LocalTime.MAX)
}
