package al.expresso.app.ui.trip

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.PopupProperties
import androidx.core.net.toUri
import al.expresso.app.R
import al.expresso.app.ui.asString
import al.expresso.app.ui.components.ExpressoScreen
import al.expresso.app.ui.components.TransportBadge
import al.expresso.app.ui.theme.ExpressoTheme
import al.expresso.app.ui.trip.TripViewModel.Field
import al.expresso.core.taxi.TaxiOffer
import al.expresso.core.taxi.TaxiReason
import al.expresso.core.transit.Route
import al.expresso.core.transit.RouteLeg
import al.expresso.core.transit.RouteResult
import al.expresso.core.transit.Station

@Composable
fun TripScreen(viewModel: TripViewModel, onBuyLine: (lineId: String) -> Unit) {
    val state by viewModel.state.collectAsState()
    val spacing = ExpressoTheme.spacing
    val focusManager = LocalFocusManager.current
    val snackbar = remember { SnackbarHostState() }
    val messageText = state.message?.asString()

    LaunchedEffect(messageText) {
        if (messageText != null) {
            viewModel.messageShown()
            snackbar.showSnackbar(messageText)
        }
    }

    ExpressoScreen(title = stringResource(R.string.tab_plan), snackbarHostState = snackbar) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Row(Modifier.padding(horizontal = spacing.md), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    StopField(
                        label = stringResource(R.string.trip_from),
                        icon = Icons.Filled.TripOrigin,
                        query = state.fromQuery,
                        chosen = state.from,
                        active = state.activeField == Field.FROM,
                        suggestions = viewModel::suggestions,
                        linesAt = { s -> viewModel.network.linesAt(s).joinToString(", ") { it.shortName } },
                        onFocus = { viewModel.setActiveField(Field.FROM) },
                        onQueryChange = { viewModel.onQueryChange(Field.FROM, it) },
                        onPick = {
                            viewModel.selectStation(Field.FROM, it)
                            focusManager.clearFocus()
                        },
                    )
                    StopField(
                        label = stringResource(R.string.trip_to),
                        icon = Icons.Filled.Place,
                        query = state.toQuery,
                        chosen = state.to,
                        active = state.activeField == Field.TO,
                        suggestions = viewModel::suggestions,
                        linesAt = { s -> viewModel.network.linesAt(s).joinToString(", ") { it.shortName } },
                        onFocus = { viewModel.setActiveField(Field.TO) },
                        onQueryChange = { viewModel.onQueryChange(Field.TO, it) },
                        onPick = {
                            viewModel.selectStation(Field.TO, it)
                            focusManager.clearFocus()
                        },
                    )
                }
                IconButton(onClick = viewModel::swap) {
                    Icon(Icons.Filled.SwapVert, contentDescription = stringResource(R.string.trip_swap))
                }
            }
            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.search()
                },
                enabled = state.canSearch,
                modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.sm),
            ) { Text(stringResource(R.string.trip_find)) }

            Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
                TransitMap(
                    network = viewModel.network,
                    result = state.result,
                    from = state.from,
                    to = state.to,
                    onStationTap = viewModel::onMapStationTap,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            state.result?.let { result ->
                Column(
                    Modifier
                        .heightIn(max = ExpressoTheme.dimens.resultPanelMax)
                        .verticalScroll(rememberScrollState())
                        .padding(spacing.md),
                ) {
                    when (result) {
                        is RouteResult.Found -> RouteCard(
                            route = result.route,
                            onBuyAll = { viewModel.buyAllSingleRides(result.route) },
                            onBuyLine = onBuyLine,
                        )
                        is RouteResult.TaxiSuggested -> TaxiCard(result)
                    }
                }
            }
        }
    }
}

@Composable
private fun StopField(
    label: String,
    icon: ImageVector,
    query: String,
    chosen: Station?,
    active: Boolean,
    suggestions: (String) -> List<Station>,
    linesAt: (Station) -> String,
    onFocus: () -> Unit,
    onQueryChange: (String) -> Unit,
    onPick: (Station) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val matches = if (chosen == null) suggestions(query) else emptyList()

    Box {
        OutlinedTextField(
            value = query,
            onValueChange = {
                onQueryChange(it)
                menuOpen = true
            },
            label = { Text(label) },
            leadingIcon = { Icon(icon, contentDescription = null) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) onFocus() },
        )
        DropdownMenu(
            expanded = menuOpen && matches.isNotEmpty(),
            onDismissRequest = { menuOpen = false },
            properties = PopupProperties(focusable = false),
        ) {
            matches.forEach { station ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(station.name)
                            Text(
                                linesAt(station),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    onClick = {
                        menuOpen = false
                        onPick(station)
                    },
                )
            }
        }
    }
}

@Composable
private fun RouteCard(route: Route, onBuyAll: () -> Unit, onBuyLine: (String) -> Unit) {
    val spacing = ExpressoTheme.spacing
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Text(
                stringResource(R.string.trip_summary, route.totalMinutes, route.totalFareLek),
                style = MaterialTheme.typography.titleMedium,
            )
            route.legs.forEachIndexed { index, leg ->
                if (index > 0) HorizontalDivider()
                when (leg) {
                    is RouteLeg.Ride -> RideRow(leg, onBuyLine)
                    is RouteLeg.Walk -> WalkRow(leg)
                }
            }
            Button(onClick = onBuyAll, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.trip_buy_all, route.rides.size, route.totalFareLek))
            }
        }
    }
}

@Composable
private fun RideRow(leg: RouteLeg.Ride, onBuyLine: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TransportBadge(leg.line.transportType)
        Spacer(Modifier.width(ExpressoTheme.spacing.md))
        Column(Modifier.weight(1f)) {
            Text(leg.line.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.trip_ride_stops, leg.from.name, leg.to.name), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(
                    R.string.trip_ride_detail,
                    pluralStringResource(R.plurals.stop_count, leg.stopCount, leg.stopCount),
                    leg.minutes,
                    leg.line.fareLek,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = { onBuyLine(leg.line.id) }) { Text(stringResource(R.string.trip_buy_leg)) }
    }
}

@Composable
private fun WalkRow(leg: RouteLeg.Walk) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.AutoMirrored.Filled.DirectionsWalk,
            contentDescription = null,
            modifier = Modifier.padding(horizontal = ExpressoTheme.spacing.sm),
        )
        Spacer(Modifier.width(ExpressoTheme.spacing.md))
        Text(
            stringResource(R.string.trip_walk, leg.meters, leg.to.name, leg.minutes),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun TaxiCard(result: RouteResult.TaxiSuggested) {
    val spacing = ExpressoTheme.spacing
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Column(Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocalTaxi, contentDescription = null)
                Spacer(Modifier.width(spacing.sm))
                Text(stringResource(R.string.taxi_title), style = MaterialTheme.typography.titleMedium)
            }
            Text(
                stringResource(
                    when (result.reason) {
                        TaxiReason.NO_ROUTE -> R.string.taxi_reason_no_route
                        TaxiReason.RANDOM -> R.string.taxi_reason_random
                        TaxiReason.FORCED -> R.string.taxi_reason_forced
                    },
                ),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                stringResource(R.string.taxi_offers_for, result.from.name, result.to.name),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            result.offers.forEach { offer ->
                TaxiOfferRow(offer) {
                    context.startActivity(Intent(Intent.ACTION_DIAL, "tel:${offer.company.phone}".toUri()))
                }
            }
        }
    }
}

@Composable
private fun TaxiOfferRow(offer: TaxiOffer, onCall: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(offer.company.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.taxi_offer_detail, offer.priceLek, offer.minutes, "%.1f".format(offer.km)),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        IconButton(onClick = onCall) {
            Icon(Icons.Filled.Call, contentDescription = stringResource(R.string.taxi_call, offer.company.name))
        }
    }
}
