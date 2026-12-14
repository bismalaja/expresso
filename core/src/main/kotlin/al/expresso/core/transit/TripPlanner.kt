package al.expresso.core.transit

import al.expresso.core.taxi.TaxiCompany
import al.expresso.core.taxi.TaxiFallbackPolicy
import al.expresso.core.taxi.TaxiOffer
import al.expresso.core.taxi.TaxiReason

sealed class RouteResult {
    data class Found(val route: Route) : RouteResult()
    data class TaxiSuggested(
        val from: Station,
        val to: Station,
        val reason: TaxiReason,
        val offers: List<TaxiOffer>,
    ) : RouteResult()
}

class TripPlanner(
    private val routePlanner: RoutePlanner,
    private val taxiPolicy: TaxiFallbackPolicy,
    private val taxiCompanies: List<TaxiCompany>,
) {
    fun plan(from: Station, to: Station): RouteResult {
        taxiPolicy.taxiReason()?.let { reason -> return suggestTaxi(from, to, reason) }
        val route = routePlanner.findRoute(from, to) ?: return suggestTaxi(from, to, TaxiReason.NO_ROUTE)
        return RouteResult.Found(route)
    }

    private fun suggestTaxi(from: Station, to: Station, reason: TaxiReason) = RouteResult.TaxiSuggested(
        from = from,
        to = to,
        reason = reason,
        offers = taxiCompanies.map { it.offerFor(from, to) }.sortedBy { it.priceLek },
    )
}
