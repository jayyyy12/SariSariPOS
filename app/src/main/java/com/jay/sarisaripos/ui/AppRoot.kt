package com.jay.sarisaripos.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jay.sarisaripos.ui.dashboard.DashboardScreen
import com.jay.sarisaripos.ui.inventory.InventoryScreen
import com.jay.sarisaripos.ui.inventory.ProductEditScreen
import com.jay.sarisaripos.ui.pos.PosScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("pos", "Sell", Icons.Default.ShoppingCart),
    Tab("inventory", "Inventory", Icons.AutoMirrored.Filled.List),
    Tab("dashboard", "Dashboard", Icons.Default.DateRange),
)

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val showBar = tabs.any { it.route == route }

    Scaffold(
        bottomBar = {
            if (showBar) NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route == tab.route,
                        onClick = { nav.goToTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "pos", modifier = Modifier.padding(padding)) {
            composable("pos") { PosScreen() }
            composable("inventory") {
                InventoryScreen(onOpenProduct = { id -> nav.navigate("product/$id") })
            }
            composable("dashboard") { DashboardScreen() }
            composable(
                "product/{productId}",
                arguments = listOf(navArgument("productId") { type = NavType.LongType }),
            ) { ProductEditScreen(onDone = { nav.popBackStack() }) }
        }
    }
}

private fun NavController.goToTab(route: String) = navigate(route) {
    popUpTo("pos") { saveState = true }
    launchSingleTop = true
    restoreState = true
}
