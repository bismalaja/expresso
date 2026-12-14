package al.expresso.app.ui.settings

import androidx.lifecycle.ViewModel
import al.expresso.app.R
import al.expresso.app.data.AppSettings
import al.expresso.app.data.WalletStore
import al.expresso.app.ui.UiText
import al.expresso.core.demo.DemoWallet
import al.expresso.core.transit.LineCatalog
import al.expresso.core.wallet.WalletImportException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDateTime

class SettingsViewModel(
    private val store: WalletStore,
    private val settings: AppSettings,
    private val lines: LineCatalog,
) : ViewModel() {

    val taxiChance: StateFlow<Float> = settings.taxiChance
    val nextTripTaxi: StateFlow<Boolean> = settings.nextTripTaxi

    fun setTaxiChance(value: Float) = settings.setTaxiChance(value)

    fun setNextTripTaxi(value: Boolean) = settings.setNextTripTaxi(value)

    private val _message = MutableStateFlow<UiText?>(null)
    val message: StateFlow<UiText?> = _message.asStateFlow()

    fun export(output: OutputStream?) {
        _message.value = try {
            if (output == null) throw IOException("No file")
            store.exportTo(output)
            UiText.Res(R.string.export_done, listOf(store.state.value.passes.size))
        } catch (e: IOException) {
            UiText.Res(R.string.export_failed)
        }
    }

    fun import(input: InputStream?) {
        _message.value = try {
            if (input == null) throw WalletImportException("The file could not be opened.")
            UiText.Res(R.string.import_done, listOf(store.importFrom(input)))
        } catch (e: WalletImportException) {
            UiText.Res(R.string.import_rejected, listOf(e.message ?: ""))
        }
    }

    fun removeExpired() {
        _message.value = UiText.Res(R.string.removed_expired, listOf(store.removeExpired(LocalDateTime.now())))
    }

    fun loadDemoWallet() {
        _message.value = UiText.Res(R.string.demo_loaded, listOf(store.addMissing(DemoWallet.passes(lines))))
    }

    fun messageShown() {
        _message.value = null
    }
}
