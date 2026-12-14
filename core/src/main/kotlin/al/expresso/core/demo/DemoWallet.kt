package al.expresso.core.demo

import al.expresso.core.model.DayPass
import al.expresso.core.model.MonthlyPass
import al.expresso.core.model.Pass
import al.expresso.core.model.PassKind
import al.expresso.core.model.SingleRidePass
import al.expresso.core.transit.LineCatalog
import java.time.LocalDateTime

object DemoWallet {

    fun passes(lines: LineCatalog, now: LocalDateTime = LocalDateTime.now()): List<Pass> {
        fun line(id: String) = lines.find(id)
        val result = mutableListOf<Pass>()

        line("bus-l15a")?.let {
            result += SingleRidePass("EXP-B-DEMO", it.id, it.name, it.transportType, it.fareLek, now.minusMinutes(10))
        }
        line("metro-m1")?.let {
            result += DayPass(
                "EXP-M-DEMO", it.id, it.name, it.transportType, it.fareLek * PassKind.DAY.priceMultiplier,
                now.minusHours(3), firstScanAt = now.minusHours(2),
            )
        }
        line("train-durres")?.let {
            result += MonthlyPass(
                "EXP-T-DEMO", it.id, it.name, it.transportType, it.fareLek * PassKind.MONTHLY.priceMultiplier,
                now.minusDays(1),
            )
        }
        line("bus-l8a")?.let {
            result += SingleRidePass(
                "EXP-B-USED", it.id, it.name, it.transportType, it.fareLek,
                now.minusDays(1).minusHours(1), firstScanAt = now.minusDays(1),
            )
        }
        line("bus-l4")?.let {
            result += DayPass(
                "EXP-B-OLD1", it.id, it.name, it.transportType, it.fareLek * PassKind.DAY.priceMultiplier,
                now.minusDays(3), firstScanAt = now.minusDays(2),
            )
        }
        return result
    }
}
