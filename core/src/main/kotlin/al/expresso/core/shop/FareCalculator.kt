package al.expresso.core.shop

import al.expresso.core.model.PassKind
import al.expresso.core.transit.Line

open class FareCalculator {
    open fun priceOf(line: Line, kind: PassKind): Int = line.fareLek * kind.priceMultiplier
}
