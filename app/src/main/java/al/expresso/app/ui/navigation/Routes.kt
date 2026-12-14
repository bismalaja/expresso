package al.expresso.app.ui.navigation

import kotlinx.serialization.Serializable

@Serializable object WalletRoute
@Serializable object PlanTripRoute
@Serializable object GateRoute
@Serializable object SettingsRoute

@Serializable data class ShopRoute(val lineId: String? = null)

@Serializable data class PassDetailRoute(val code: String)
