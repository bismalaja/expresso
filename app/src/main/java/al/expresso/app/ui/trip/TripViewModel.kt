package al.expresso.app.ui.trip

import androidx.lifecycle.ViewModel
import al.expresso.app.R
import al.expresso.app.data.WalletStore
import al.expresso.app.ui.UiText
import al.expresso.core.model.PassKind
import al.expresso.core.shop.PassShop
import al.expresso.core.transit.Route
import al.expresso.core.transit.RouteResult
import al.expresso.core.transit.Station
import al.expresso.core.transit.TransitNetwork
import al.expresso.core.transit.TripPlanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TripViewModel(
    val network: TransitNetwork,
    private val tripPlanner: TripPlanner,
    private val store: WalletStore,
    private val shop: PassShop,
) : ViewModel() {

    enum class Field { FROM, TO }

    data class UiState(
        val fromQuery: String = "",
        val toQuery: String = "",
        val from: Station? = null,
        val to: Station? = null,
        val activeField: Field = Field.FROM,
        val result: RouteResult? = null,
        val message: UiText? = null,
    ) {
        val canSearch: Boolean get() = from != null && to != null && from.id != to.id
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun suggestions(query: String): List<Station> = network.searchStations(query, limit = 6)

    fun setActiveField(field: Field) = _state.update { it.copy(activeField = field) }

    fun onQueryChange(field: Field, text: String) = _state.update {
        when (field) {
            Field.FROM -> it.copy(fromQuery = text, from = null, result = null)
            Field.TO -> it.copy(toQuery = text, to = null, result = null)
        }
    }

    fun selectStation(field: Field, station: Station) = _state.update {
        when (field) {
            Field.FROM -> it.copy(from = station, fromQuery = station.name, activeField = Field.TO, result = null)
            Field.TO -> it.copy(to = station, toQuery = station.name, result = null)
        }
    }

    fun onMapStationTap(station: Station) = selectStation(_state.value.activeField, station)

    fun swap() = _state.update {
        it.copy(from = it.to, to = it.from, fromQuery = it.toQuery, toQuery = it.fromQuery, result = null)
    }

    fun search() {
        val current = _state.value
        val from = current.from ?: return
        val to = current.to ?: return
        _state.update { it.copy(result = tripPlanner.plan(from, to)) }
    }

    fun buyAllSingleRides(route: Route) {
        val bought = store.afterChange { route.rides.map { shop.buy(it.line, PassKind.SINGLE_RIDE) } }
        _state.update {
            it.copy(message = UiText.Res(R.string.trip_bought, listOf(bought.size, bought.sumOf { p -> p.priceLek })))
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }
}
