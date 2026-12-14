package al.expresso.core.shop

import al.expresso.core.model.DayPass
import al.expresso.core.model.MonthlyPass
import al.expresso.core.model.Pass
import al.expresso.core.model.PassKind
import al.expresso.core.model.SingleRidePass
import al.expresso.core.model.TransportType
import al.expresso.core.transit.Line
import al.expresso.core.wallet.Wallet
import java.time.LocalDateTime
import kotlin.random.Random

class PassShop(
    private val wallet: Wallet,
    private val fareCalculator: FareCalculator = FareCalculator(),
    private val random: Random = Random.Default,
) {

    fun quote(line: Line, kind: PassKind): Int = fareCalculator.priceOf(line, kind)

    fun buy(line: Line, kind: PassKind, now: LocalDateTime = LocalDateTime.now()): Pass {
        val code = newUniqueCode(line.transportType)
        val price = quote(line, kind)
        val pass = when (kind) {
            PassKind.SINGLE_RIDE -> SingleRidePass(code, line.id, line.name, line.transportType, price, now)
            PassKind.DAY -> DayPass(code, line.id, line.name, line.transportType, price, now)
            PassKind.MONTHLY -> MonthlyPass(code, line.id, line.name, line.transportType, price, now)
        }
        wallet.add(pass)
        return pass
    }

    private fun newUniqueCode(type: TransportType): String {
        while (true) {
            val suffix = (1..4).map { CODE_CHARS[random.nextInt(CODE_CHARS.length)] }.joinToString("")
            val code = "EXP-${type.letter}-$suffix"
            if (wallet.find(code) == null) return code
        }
    }

    private companion object {
        const val CODE_CHARS = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
    }
}
