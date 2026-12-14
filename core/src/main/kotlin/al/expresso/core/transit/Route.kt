package al.expresso.core.transit

import al.expresso.core.util.Geo

sealed class RouteLeg {
    abstract val from: Station
    abstract val to: Station
    abstract val minutes: Int

    data class Ride(val line: Line, val stops: List<Station>, override val minutes: Int) : RouteLeg() {
        override val from: Station get() = stops.first()
        override val to: Station get() = stops.last()
        val stopCount: Int get() = stops.size - 1

        fun shape(): List<List<Double>> {
            val path = line.path
            if (path.size < 2) return stops.map { listOf(it.lat, it.lon) }
            val start = nearestIndex(path, from)
            val end = nearestIndex(path, to)
            val part = if (start <= end) path.subList(start, end + 1) else path.subList(end, start + 1).reversed()
            return if (part.size >= 2) part else stops.map { listOf(it.lat, it.lon) }
        }

        private fun nearestIndex(path: List<List<Double>>, station: Station): Int =
            path.indices.minBy { i -> Geo.distanceMeters(path[i][0], path[i][1], station.lat, station.lon) }
    }

    data class Walk(
        override val from: Station,
        override val to: Station,
        val meters: Int,
        override val minutes: Int,
    ) : RouteLeg()
}

data class Route(val legs: List<RouteLeg>) {
    val rides: List<RouteLeg.Ride> get() = legs.filterIsInstance<RouteLeg.Ride>()
    val totalMinutes: Int get() = legs.sumOf { it.minutes }
    val totalFareLek: Int get() = rides.sumOf { it.line.fareLek }
}
