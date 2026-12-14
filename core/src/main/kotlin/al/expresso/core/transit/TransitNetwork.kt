package al.expresso.core.transit

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.text.Normalizer

class TransitNetwork(
    val stations: List<Station>,
    private val lines: List<Line>,
) : LineCatalog {

    private val stationsById = stations.associateBy { it.id }
    private val linesByStation: Map<String, List<Line>> =
        stations.associate { station -> station.id to lines.filter { station.id in it.stationIds } }

    override fun all(): List<Line> = lines

    fun station(id: String): Station? = stationsById[id]

    fun stationsOf(line: Line): List<Station> = line.stationIds.mapNotNull(::station)

    fun linesAt(station: Station): List<Line> = linesByStation[station.id].orEmpty()

    fun searchStations(query: String, limit: Int = 8): List<Station> {
        val q = normalize(query)
        if (q.isBlank()) return emptyList()
        return stations
            .filter { normalize(it.name).contains(q) }
            .sortedWith(compareBy({ !normalize(it.name).startsWith(q) }, { it.name }))
            .take(limit)
    }

    @Serializable
    private data class NetworkFile(val stations: List<Station>, val lines: List<Line>)

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun fromJson(text: String): TransitNetwork {
            val file = json.decodeFromString(NetworkFile.serializer(), text)
            return TransitNetwork(file.stations, file.lines)
        }

        private fun normalize(text: String): String =
            Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").trim()
    }
}
