package al.expresso.app.ui.wallet

import androidx.lifecycle.ViewModel
import al.expresso.app.data.WalletStore
import kotlinx.coroutines.flow.StateFlow

class WalletViewModel(store: WalletStore) : ViewModel() {
    val state: StateFlow<WalletStore.Snapshot> = store.state
}
