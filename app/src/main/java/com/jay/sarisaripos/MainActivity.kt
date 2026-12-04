package com.jay.sarisaripos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jay.sarisaripos.ui.inventory.InventoryScreen
import com.jay.sarisaripos.ui.inventory.ProductEditScreen
import com.jay.sarisaripos.ui.theme.SariSariTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SariSariTheme {
                val nav = rememberNavController()
                NavHost(nav, startDestination = "inventory") {
                    composable("inventory") {
                        InventoryScreen(onOpenProduct = { id -> nav.navigate("product/$id") })
                    }
                    composable(
                        "product/{productId}",
                        arguments = listOf(navArgument("productId") { type = NavType.LongType }),
                    ) {
                        ProductEditScreen(onDone = { nav.popBackStack() })
                    }
                }
            }
        }
    }
}
