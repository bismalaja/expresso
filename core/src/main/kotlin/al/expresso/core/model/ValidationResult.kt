package al.expresso.core.model

sealed class ValidationResult {
    abstract val message: String

    data class Accepted(override val message: String) : ValidationResult()
    data class Rejected(override val message: String) : ValidationResult()

    val isAccepted: Boolean get() = this is Accepted
}
