package al.expresso.core.transit

import al.expresso.core.util.Geo
import kotlinx.serialization.Serializable

@Serializable
data class Station(
    val id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
) {
    fun distanceTo(other: Station): Double = Geo.distanceMeters(lat, lon, other.lat, other.lon)
}
