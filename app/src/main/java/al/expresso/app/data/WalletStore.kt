package al.expresso.app.data

import al.expresso.core.model.Pass
import al.expresso.core.wallet.Wallet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDateTime

class WalletStore(private val wallet: Wallet) {

    data class Snapshot(val passes: List<Pass>, val revision: Int)

    private val _state = MutableStateFlow(Snapshot(wallet.all, 0))
    val state: StateFlow<Snapshot> = _state.asStateFlow()

    fun find(code: String): Pass? = wallet.find(code)

    fun exportTo(output: OutputStream) = wallet.exportTo(output)

    fun importFrom(input: InputStream): Int = wallet.importFrom(input).also { publish() }

    fun removeExpired(now: LocalDateTime): Int = wallet.removeExpired(now).also { publish() }

    fun addMissing(newPasses: List<Pass>): Int {
        val added = newPasses.filter { wallet.find(it.code) == null }
        added.forEach(wallet::add)
        publish()
        return added.size
    }

    fun recordScan(pass: Pass, now: LocalDateTime) {
        wallet.recordScan(pass, now)
        publish()
    }

    fun <T> afterChange(action: () -> T): T = action().also { publish() }

    private fun publish() {
        _state.value = Snapshot(wallet.all, _state.value.revision + 1)
    }
}
