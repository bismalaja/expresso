package al.expresso.app.ui.shop

import androidx.lifecycle.ViewModel
import al.expresso.app.data.WalletStore
import al.expresso.core.model.Pass
import al.expresso.core.model.PassKind
import al.expresso.core.shop.PassShop
import al.expresso.core.transit.Line
import al.expresso.core.transit.LineCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ShopViewModel(
    private val store: WalletStore,
    private val shop: PassShop,
    catalog: LineCatalog,
    preselectedLineId: String?,
) : ViewModel() {

    data class UiState(
        val lines: List<Line>,
        val selectedLine: Line?,
        val selectedKind: PassKind,
        val priceLek: Int?,
    )

    private val _state = MutableStateFlow(
        stateFor(catalog.all().sortedBy { it.transportType.ordinal }, preselectedLineId?.let(catalog::find), PassKind.SINGLE_RIDE),
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun selectLine(line: Line) {
        _state.value = stateFor(_state.value.lines, line, _state.value.selectedKind)
    }

    fun selectKind(kind: PassKind) {
        _state.value = stateFor(_state.value.lines, _state.value.selectedLine, kind)
    }

    fun buy(): Pass? {
        val current = _state.value
        val line = current.selectedLine ?: return null
        return store.afterChange { shop.buy(line, current.selectedKind) }
    }

    private fun stateFor(lines: List<Line>, line: Line?, kind: PassKind) =
        UiState(lines, line, kind, line?.let { shop.quote(it, kind) })
}
