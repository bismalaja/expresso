package al.expresso.core.taxi

import al.expresso.core.transit.Station
import kotlin.math.roundToInt

data class TaxiCompany(
    val name: String,
    val phone: String,
    val baseFareLek: Int,
    val perKmLek: Int,
    val averageSpeedKmh: Int = 25,
) {
    fun offerFor(from: Station, to: Station): TaxiOffer {
        val km = from.distanceTo(to) * DETOUR_FACTOR / 1000
        val price = ((baseFareLek + perKmLek * km) / 10).roundToInt() * 10
        val minutes = PICKUP_MINUTES + (km / averageSpeedKmh * 60).roundToInt()
        return TaxiOffer(this, price, minutes, km)
    }

    private companion object {
        const val DETOUR_FACTOR = 1.3
        const val PICKUP_MINUTES = 5
    }
}

data class TaxiOffer(val company: TaxiCompany, val priceLek: Int, val minutes: Int, val km: Double)

object MockTaxiCompanies {
    val all = listOf(
        TaxiCompany("Taxi Skanderbeg", "+355 4 200 1001", baseFareLek = 300, perKmLek = 100),
        TaxiCompany("Shqiponja Cab", "+355 4 200 2002", baseFareLek = 250, perKmLek = 110),
        TaxiCompany("Tirana Express Taxi", "+355 4 200 3003", baseFareLek = 350, perKmLek = 90),
    )
}
