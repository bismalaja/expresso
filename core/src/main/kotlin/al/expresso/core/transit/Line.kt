package al.expresso.core.transit

import al.expresso.core.model.TransportType
import kotlinx.serialization.Serializable

@Serializable
data class Line(
    val id: String,
    val name: String,
    val transportType: TransportType,
    val fareLek: Int = transportType.baseFareLek,
    val stationIds: List<String> = emptyList(),
    val path: List<List<Double>> = emptyList(),
) {
    val shortName: String
        get() = name.substringBefore(' ').takeIf { Regex("^[A-Z]+[0-9]").containsMatchIn(it) } ?: name
}

interface LineCatalog {
    fun all(): List<Line>
    fun find(id: String): Line? = all().firstOrNull { it.id == id }
}
