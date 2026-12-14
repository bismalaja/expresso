package al.expresso.core.model

enum class PassKind(val displayName: String, val priceMultiplier: Int) {
    SINGLE_RIDE("Single ride", 1),
    DAY("Day pass", 4),
    MONTHLY("Monthly pass", 60),
}
