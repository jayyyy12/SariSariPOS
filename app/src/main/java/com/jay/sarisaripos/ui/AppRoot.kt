package com.jay.sarisaripos.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jay.sarisaripos.ui.inventory.InventoryScreen
import com.jay.sarisaripos.ui.inventory.ProductEditScreen
import com.jay.sarisaripos.ui.pos.PosScreen

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val showBar = route == "pos" || route == "inventory"

    Scaffold(
        bottomBar = {
            if (showBar) NavigationBar {
                NavigationBarItem(
                    selected = route == "pos",
                    onClick = { nav.goToTab("pos") },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = null) },
                    label = { Text("Sell") },
                )
                NavigationBarItem(
                    selected = route == "inventory",
                    onClick = { nav.goToTab("inventory") },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text("Inventory") },
                )
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = "pos", modifier = Modifier.padding(padding)) {
            composable("pos") { PosScreen() }
            composable("inventory") {
                InventoryScreen(onOpenProduct = { id -> nav.navigate("product/$id") })
            }
            composable(
                "product/{productId}",
                arguments = listOf(navArgument("productId") { type = NavType.LongType }),
            ) { ProductEditScreen(onDone = { nav.popBackStack() }) }
        }
    }
}

private fun androidx.navigation.NavController.goToTab(route: String) = navigate(route) {
    popUpTo("pos") { saveState = true }
    launchSingleTop = true
    restoreState = true
}
