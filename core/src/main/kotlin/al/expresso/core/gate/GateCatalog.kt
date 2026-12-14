package al.expresso.core.gate

import al.expresso.core.transit.TransitNetwork
import al.expresso.core.wallet.Wallet

interface GateCatalog {
    fun all(): List<Gate>
}

class NetworkGateCatalog(network: TransitNetwork, wallet: Wallet) : GateCatalog {

    private val gates: List<Gate> = network.all().mapNotNull { line ->
        val firstStation = network.stationsOf(line).firstOrNull() ?: return@mapNotNull null
        Gate("gate-${line.id}", firstStation.name, line, wallet)
    }

    override fun all(): List<Gate> = gates
}
