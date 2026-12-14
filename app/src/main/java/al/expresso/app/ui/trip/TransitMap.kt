package al.expresso.app.ui.trip

import android.graphics.DashPathEffect
import android.graphics.drawable.GradientDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import al.expresso.app.ui.components.color
import al.expresso.app.ui.theme.ExpressoTheme
import al.expresso.core.model.TransportType
import al.expresso.core.transit.RouteLeg
import al.expresso.core.transit.RouteResult
import al.expresso.core.transit.Station
import al.expresso.core.transit.TransitNetwork
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

private data class MapStyle(
    val bus: Int,
    val metro: Int,
    val train: Int,
    val walk: Int,
    val taxi: Int,
    val station: Int,
    val stationSelected: Int,
    val stationStroke: Int,
    val stationPx: Int,
    val stationSelectedPx: Int,
    val linePx: Float,
    val routePx: Float,
) {
    fun colorOf(type: TransportType) = when (type) {
        TransportType.BUS -> bus
        TransportType.METRO -> metro
        TransportType.TRAIN -> train
    }
}

private class ZoomTracker { var last: Any? = null }

@Composable
fun TransitMap(
    network: TransitNetwork,
    result: RouteResult?,
    from: Station?,
    to: Station?,
    onStationTap: (Station) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val density = LocalDensity.current
    fun Dp.px() = with(density) { toPx() }

    val style = MapStyle(
        bus = TransportType.BUS.color().toArgb(),
        metro = TransportType.METRO.color().toArgb(),
        train = TransportType.TRAIN.color().toArgb(),
        walk = ExpressoTheme.colors.mapWalk.toArgb(),
        taxi = ExpressoTheme.colors.taxi.toArgb(),
        station = ExpressoTheme.colors.mapStation.toArgb(),
        stationSelected = ExpressoTheme.colors.mapStationSelected.toArgb(),
        stationStroke = ExpressoTheme.colors.mapStationStroke.toArgb(),
        stationPx = ExpressoTheme.dimens.mapStation.px().toInt(),
        stationSelectedPx = ExpressoTheme.dimens.mapStationSelected.px().toInt(),
        linePx = ExpressoTheme.dimens.mapLineWidth.px(),
        routePx = ExpressoTheme.dimens.mapRouteWidth.px(),
    )

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 9.0
            controller.setZoom(13.5)
            controller.setCenter(GeoPoint(TIRANA_CENTER_LAT, TIRANA_CENTER_LON))
        }
    }
    val zoomTracker = remember { ZoomTracker() }
    val currentOnTap by rememberUpdatedState(onStationTap)

    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            drawOverlays(map, network, result, from, to, style) { currentOnTap(it) }
            if (result !== zoomTracker.last) {
                zoomTracker.last = result
                zoomToResult(map, result)
            }
        },
    )
}

private fun drawOverlays(
    map: MapView,
    network: TransitNetwork,
    result: RouteResult?,
    from: Station?,
    to: Station?,
    style: MapStyle,
    onStationTap: (Station) -> Unit,
) {
    map.overlays.clear()

    val lineAlpha = if (result == null) 170 else 60
    for (line in network.all()) {
        map.overlays.add(polyline(line.path.toGeoPoints(), style.colorOf(line.transportType), style.linePx, lineAlpha))
    }

    when (result) {
        is RouteResult.Found -> for (leg in result.route.legs) {
            when (leg) {
                is RouteLeg.Ride -> map.overlays.add(
                    polyline(leg.shape().toGeoPoints(), style.colorOf(leg.line.transportType), style.routePx, 255),
                )
                is RouteLeg.Walk -> map.overlays.add(
                    polyline(listOf(leg.from.geo(), leg.to.geo()), style.walk, style.routePx * 0.7f, 255, dashed = true),
                )
            }
        }
        is RouteResult.TaxiSuggested -> map.overlays.add(
            polyline(listOf(result.from.geo(), result.to.geo()), style.taxi, style.routePx, 255, dashed = true),
        )
        null -> Unit
    }

    val visibleStations = when (result) {
        is RouteResult.Found -> result.route.legs.flatMap { leg ->
            when (leg) {
                is RouteLeg.Ride -> leg.stops
                is RouteLeg.Walk -> listOf(leg.from, leg.to)
            }
        }.distinctBy { it.id }
        is RouteResult.TaxiSuggested -> listOf(result.from, result.to)
        null -> network.stations
    }
    val normalDot = dot(style.station, style.stationStroke, style.stationPx)
    val selectedDot = dot(style.stationSelected, style.stationStroke, style.stationSelectedPx)
    for (station in visibleStations) {
        val selected = station.id == from?.id || station.id == to?.id
        map.overlays.add(
            Marker(map).apply {
                position = station.geo()
                icon = if (selected) selectedDot else normalDot
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = station.name
                infoWindow = null
                setOnMarkerClickListener { _, _ ->
                    onStationTap(station)
                    true
                }
            },
        )
    }
    map.invalidate()
}

private fun zoomToResult(map: MapView, result: RouteResult?) {
    val points = when (result) {
        is RouteResult.Found -> result.route.legs.flatMap { leg ->
            when (leg) {
                is RouteLeg.Ride -> leg.shape().toGeoPoints()
                is RouteLeg.Walk -> listOf(leg.from.geo(), leg.to.geo())
            }
        }
        is RouteResult.TaxiSuggested -> listOf(result.from.geo(), result.to.geo())
        null -> return
    }
    if (points.size < 2) return
    map.post { map.zoomToBoundingBox(BoundingBox.fromGeoPoints(points).increaseByScale(1.3f), true) }
}

private fun polyline(points: List<GeoPoint>, color: Int, width: Float, alpha: Int, dashed: Boolean = false) =
    Polyline().apply {
        setPoints(points)
        outlinePaint.color = color
        outlinePaint.alpha = alpha
        outlinePaint.strokeWidth = width
        if (dashed) outlinePaint.pathEffect = DashPathEffect(floatArrayOf(width * 2, width * 1.5f), 0f)
        infoWindow = null
    }

private fun dot(fill: Int, stroke: Int, sizePx: Int) = GradientDrawable().apply {
    shape = GradientDrawable.OVAL
    setColor(fill)
    setStroke((sizePx / 5).coerceAtLeast(2), stroke)
    setSize(sizePx, sizePx)
}

private fun Station.geo() = GeoPoint(lat, lon)

private fun List<List<Double>>.toGeoPoints() = map { GeoPoint(it[0], it[1]) }

private const val TIRANA_CENTER_LAT = 41.3275
private const val TIRANA_CENTER_LON = 19.8187
