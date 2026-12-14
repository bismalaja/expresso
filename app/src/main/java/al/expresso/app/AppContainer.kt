package al.expresso.app

import android.content.Context
import al.expresso.app.data.AppSettings
import al.expresso.app.data.WalletStore
import al.expresso.core.gate.GateCatalog
import al.expresso.core.gate.NetworkGateCatalog
import al.expresso.core.shop.PassShop
import al.expresso.core.taxi.CombinedTaxiPolicy
import al.expresso.core.taxi.ForcedNextTripPolicy
import al.expresso.core.taxi.MockTaxiCompanies
import al.expresso.core.taxi.RandomChancePolicy
import al.expresso.core.transit.LineCatalog
import al.expresso.core.transit.RoutePlanner
import al.expresso.core.transit.TransitNetwork
import al.expresso.core.transit.TripPlanner
import al.expresso.core.wallet.JsonFileWalletStorage
import al.expresso.core.wallet.Wallet
import al.expresso.core.wallet.WalletImportException
import java.io.File

class AppContainer(context: Context) {

    private val walletFile = File(context.filesDir, "wallet.json")
    private val wallet: Wallet = createWallet()

    val settings = AppSettings(context)
    val walletStore = WalletStore(wallet)

    val network: TransitNetwork = TransitNetwork.fromJson(
        context.assets.open(NETWORK_ASSET).bufferedReader().use { it.readText() },
    )
    val lineCatalog: LineCatalog = network
    val passShop = PassShop(wallet)
    val gateCatalog: GateCatalog = NetworkGateCatalog(network, wallet)

    val tripPlanner = TripPlanner(
        routePlanner = RoutePlanner(network),
        taxiPolicy = CombinedTaxiPolicy(
            ForcedNextTripPolicy(
                isArmed = { settings.nextTripTaxi.value },
                disarm = { settings.setNextTripTaxi(false) },
            ),
            RandomChancePolicy(chance = { settings.taxiChance.value.toDouble() }),
        ),
        taxiCompanies = MockTaxiCompanies.all,
    )

    private fun createWallet(): Wallet = try {
        Wallet(JsonFileWalletStorage(walletFile))
    } catch (e: WalletImportException) {
        walletFile.renameTo(File(walletFile.parentFile, "wallet-broken.json"))
        Wallet(JsonFileWalletStorage(walletFile))
    }

    private companion object {
        const val NETWORK_ASSET = "tirana_network.json"
    }
}
