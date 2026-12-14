@file:UseSerializers(LocalDateTimeSerializer::class)

package al.expresso.core.model

import al.expresso.core.util.LocalDateTimeSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import java.time.LocalDateTime

@Serializable
@SerialName("single")
class SingleRidePass(
    override val code: String,
    override val lineId: String,
    override val lineName: String,
    override val transportType: TransportType,
    override val priceLek: Int,
    override val purchasedAt: LocalDateTime,
    override var firstScanAt: LocalDateTime? = null,
) : Pass() {

    override val kind: PassKind get() = PassKind.SINGLE_RIDE

    override fun validate(now: LocalDateTime): ValidationResult {
        val usedAt = firstScanAt
        return if (usedAt == null) {
            ValidationResult.Accepted("Single ride accepted. Have a good trip!")
        } else {
            ValidationResult.Rejected("This single ride was already used on ${usedAt.toLocalDate()} at ${usedAt.toLocalTime().withNano(0)}.")
        }
    }

    override fun validUntil(): LocalDateTime? = null
}
