package al.expresso.core.gate

import al.expresso.core.model.ValidationResult
import al.expresso.core.transit.Line
import al.expresso.core.wallet.Wallet
import java.time.LocalDateTime

class Gate(
    val id: String,
    val stationName: String,
    val line: Line,
    private val wallet: Wallet,
) {

    fun scan(code: String, now: LocalDateTime = LocalDateTime.now()): ValidationResult {
        val pass = wallet.find(code)
            ?: return ValidationResult.Rejected("Unknown pass code \"$code\".")

        if (pass.transportType != line.transportType) {
            return ValidationResult.Rejected(
                "This is a ${line.transportType.displayName.lowercase()} gate. " +
                    "A ${pass.transportType.displayName.lowercase()} pass can't be used here.",
            )
        }
        if (pass.lineId != line.id) {
            return ValidationResult.Rejected("This pass is for ${pass.lineName}, not ${line.name}.")
        }

        val result = pass.validate(now)
        if (result.isAccepted) wallet.recordScan(pass, now)
        return result
    }
}
