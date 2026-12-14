package al.expresso.app.ui.gate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import al.expresso.app.data.WalletStore
import al.expresso.core.gate.Gate
import al.expresso.core.gate.GateCatalog
import al.expresso.core.model.ValidationResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GateViewModel(
    private val store: WalletStore,
    gateCatalog: GateCatalog,
) : ViewModel() {

    sealed interface ReaderState {
        data object Idle : ReaderState
        data object Reading : ReaderState
        data class Done(val result: ValidationResult) : ReaderState
    }

    data class UiState(
        val gates: List<Gate>,
        val selectedGate: Gate?,
        val selectedPassCode: String?,
        val reader: ReaderState,
    )

    val wallet: StateFlow<WalletStore.Snapshot> = store.state

    private val _state = MutableStateFlow(
        UiState(gateCatalog.all(), gateCatalog.all().firstOrNull(), null, ReaderState.Idle),
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun selectGate(gate: Gate) = _state.update { it.copy(selectedGate = gate, reader = ReaderState.Idle) }

    fun selectPass(code: String) = _state.update { it.copy(selectedPassCode = code, reader = ReaderState.Idle) }

    fun tap() {
        val current = _state.value
        val gate = current.selectedGate ?: return
        val code = current.selectedPassCode ?: return
        if (current.reader == ReaderState.Reading) return

        _state.update { it.copy(reader = ReaderState.Reading) }
        viewModelScope.launch {
            delay(SIMULATED_READ_MS)
            val result = store.afterChange { gate.scan(code) }
            _state.update { it.copy(reader = ReaderState.Done(result)) }
        }
    }

    private companion object {
        const val SIMULATED_READ_MS = 1200L
    }
}
