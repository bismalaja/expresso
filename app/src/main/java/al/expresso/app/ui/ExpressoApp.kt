package al.expresso.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import al.expresso.app.AppContainer
import al.expresso.app.ui.gate.GateScreen
import al.expresso.app.ui.gate.GateViewModel
import kotlin.reflect.KClass
import al.expresso.app.R
import al.expresso.app.ui.navigation.GateRoute
import al.expresso.app.ui.navigation.PassDetailRoute
import al.expresso.app.ui.navigation.PlanTripRoute
import al.expresso.app.ui.navigation.SettingsRoute
import al.expresso.app.ui.navigation.ShopRoute
import al.expresso.app.ui.navigation.WalletRoute
import al.expresso.app.ui.trip.TripScreen
import al.expresso.app.ui.trip.TripViewModel
import al.expresso.app.ui.settings.SettingsScreen
import al.expresso.app.ui.settings.SettingsViewModel
import al.expresso.app.ui.shop.ShopScreen
import al.expresso.app.ui.shop.ShopViewModel
import al.expresso.app.ui.wallet.PassDetailScreen
import al.expresso.app.ui.wallet.WalletScreen
import al.expresso.app.ui.wallet.WalletViewModel

private data class Tab(
    val route: Any,
    @StringRes val label: Int,
    val icon: ImageVector,
    val childRoutes: List<KClass<*>> = emptyList(),
) {
    fun isSelected(destination: NavDestination?): Boolean {
        val routes = listOf(route::class) + childRoutes
        return destination?.hierarchy?.any { dest -> routes.any { dest.hasRoute(it) } } == true
    }
}

private val tabs = listOf(
    Tab(
        WalletRoute, R.string.tab_wallet, Icons.Filled.AccountBalanceWallet,
        childRoutes = listOf(ShopRoute::class, PassDetailRoute::class),
    ),
    Tab(PlanTripRoute, R.string.tab_plan, Icons.Filled.Map),
    Tab(GateRoute, R.string.tab_gate, Icons.Filled.Nfc),
    Tab(SettingsRoute, R.string.tab_settings, Icons.Filled.Settings),
)

@Composable
fun ExpressoApp(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = tab.isSelected(currentDestination),
                        onClick = {
                            if (tab.isSelected(currentDestination)) {
                                navController.popBackStack(tab.route, inclusive = false)
                                return@NavigationBarItem
                            }
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = WalletRoute,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
        ) {
            composable<WalletRoute> {
                WalletScreen(
                    viewModel = viewModel { WalletViewModel(container.walletStore) },
                    onBuyPass = { navController.navigate(ShopRoute()) },
                    onOpenPass = { code -> navController.navigate(PassDetailRoute(code)) },
                )
            }
            composable<PassDetailRoute> { entry ->
                PassDetailScreen(
                    code = entry.toRoute<PassDetailRoute>().code,
                    viewModel = viewModel { WalletViewModel(container.walletStore) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable<ShopRoute> { entry ->
                val route = entry.toRoute<ShopRoute>()
                ShopScreen(
                    viewModel = viewModel {
                        ShopViewModel(container.walletStore, container.passShop, container.lineCatalog, route.lineId)
                    },
                    onBack = { navController.popBackStack() },
                    onBought = { code ->
                        navController.navigate(PassDetailRoute(code)) {
                            popUpTo<ShopRoute> { inclusive = true }
                        }
                    },
                )
            }
            composable<PlanTripRoute> {
                TripScreen(
                    viewModel = viewModel {
                        TripViewModel(container.network, container.tripPlanner, container.walletStore, container.passShop)
                    },
                    onBuyLine = { lineId -> navController.navigate(ShopRoute(lineId)) },
                )
            }
            composable<GateRoute> {
                GateScreen(viewModel { GateViewModel(container.walletStore, container.gateCatalog) })
            }
            composable<SettingsRoute> {
                SettingsScreen(viewModel { SettingsViewModel(container.walletStore, container.settings, container.lineCatalog) })
            }
        }
    }
}
