package al.expresso.core.transit

import al.expresso.core.model.TransportType
import java.util.PriorityQueue
import kotlin.math.ceil

class RoutePlanner(
    private val network: TransitNetwork,
    private val maxWalkMeters: Double = 400.0,
    private val boardingMinutes: Double = 5.0,
) {

    private data class State(val stationId: String, val lineId: String?)

    private data class Step(val previous: State, val line: Line?, val minutes: Double)

    private val rideEdges: Map<String, List<Pair<Line, String>>> = buildMap<String, MutableList<Pair<Line, String>>> {
        for (line in network.all()) {
            for ((a, b) in line.stationIds.zipWithNext()) {
                getOrPut(a) { mutableListOf() }.add(line to b)
                getOrPut(b) { mutableListOf() }.add(line to a)
            }
        }
    }

    private val walkEdges: Map<String, List<Pair<String, Double>>> = network.stations.associate { s ->
        s.id to network.stations
            .filter { it.id != s.id }
            .map { it.id to s.distanceTo(it) }
            .filter { it.second <= maxWalkMeters }
    }

    fun findRoute(from: Station, to: Station): Route? {
        if (from.id == to.id) return null

        val start = State(from.id, null)
        val best = mutableMapOf(start to 0.0)
        val cameFrom = mutableMapOf<State, Step>()
        val queue = PriorityQueue<Pair<Double, State>>(compareBy { it.first })
        queue.add(0.0 to start)

        while (queue.isNotEmpty()) {
            val (time, state) = queue.poll()
            if (time > best.getValue(state)) continue
            if (state.stationId == to.id) return buildRoute(state, cameFrom)

            for ((next, step) in neighbours(state)) {
                val newTime = time + step.minutes
                if (newTime < (best[next] ?: Double.MAX_VALUE)) {
                    best[next] = newTime
                    cameFrom[next] = step
                    queue.add(newTime to next)
                }
            }
        }
        return null
    }

    private fun neighbours(state: State): List<Pair<State, Step>> {
        val here = network.station(state.stationId) ?: return emptyList()
        val result = mutableListOf<Pair<State, Step>>()

        for ((line, nextId) in rideEdges[state.stationId].orEmpty()) {
            val next = network.station(nextId) ?: continue
            val boarding = if (line.id != state.lineId) boardingMinutes else 0.0
            val minutes = boarding + here.distanceTo(next) / metersPerMinute(line.transportType) + STOP_DWELL_MINUTES
            result += State(nextId, line.id) to Step(state, line, minutes)
        }
        for ((nextId, meters) in walkEdges[state.stationId].orEmpty()) {
            result += State(nextId, null) to Step(state, null, meters / WALK_METERS_PER_MINUTE)
        }
        return result
    }

    private fun buildRoute(end: State, cameFrom: Map<State, Step>): Route {
        val steps = mutableListOf<Pair<State, Step>>()
        var state = end
        while (true) {
            val step = cameFrom[state] ?: break
            steps.add(0, state to step)
            state = step.previous
        }

        val legs = mutableListOf<RouteLeg>()
        var i = 0
        while (i < steps.size) {
            val line = steps[i].second.line
            var j = i
            while (j + 1 < steps.size && steps[j + 1].second.line?.id == line?.id && line != null) j++

            val first = network.station(steps[i].second.previous.stationId)!!
            val visited = steps.subList(i, j + 1).map { network.station(it.first.stationId)!! }
            val minutes = ceil(steps.subList(i, j + 1).sumOf { it.second.minutes }).toInt()
            legs += if (line != null) {
                RouteLeg.Ride(line, listOf(first) + visited, minutes)
            } else {
                RouteLeg.Walk(first, visited.last(), first.distanceTo(visited.last()).toInt(), minutes)
            }
            i = j + 1
        }
        return Route(legs)
    }

    private fun metersPerMinute(type: TransportType): Double = when (type) {
        TransportType.BUS -> 300.0
        TransportType.METRO -> 580.0
        TransportType.TRAIN -> 830.0
    }

    private companion object {
        const val WALK_METERS_PER_MINUTE = 80.0
        const val STOP_DWELL_MINUTES = 0.5
    }
}
