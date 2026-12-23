package com.loopsai.chatexample

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.loopsai.chatexample.chat.ChatIntent
import com.loopsai.chatexample.chat.launchChat
import com.loopsai.chatexample.components.ChatFab
import com.loopsai.chatexample.data.Bag
import com.loopsai.chatexample.data.Catalog
import com.loopsai.chatexample.data.TestResults
import com.loopsai.chatexample.screens.BagScreen
import com.loopsai.chatexample.screens.CapturedEventsScreen
import com.loopsai.chatexample.screens.ProductDetailScreen
import com.loopsai.chatexample.screens.ProfileScreen
import com.loopsai.chatexample.screens.SearchScreen
import com.loopsai.chatexample.screens.TestScenariosScreen
import com.loopsai.chatexample.screens.ShopScreen
import com.loopsai.chatexample.ui.theme.ChatExampleTheme

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab("shop", "Shop", Icons.Filled.ShoppingBag),
    Tab("search", "Search", Icons.Filled.Search),
    Tab("bag", "Bag", Icons.Outlined.ShoppingCart),
    Tab("profile", "Profile", Icons.Filled.Person)
)

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Catalog.load(applicationContext)
        TestResults.load(applicationContext)
        com.loopsai.chatexample.data.AppState.init(applicationContext)
        enableEdgeToEdge()
        setContent { ChatExampleTheme { AppRoot() } }
    }
}

@Composable
private fun AppRoot() {
    val nav = rememberNavController()
    val context = LocalContext.current
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val isTab = TABS.any { it.route == route }

    Scaffold(
        bottomBar = {
            if (isTab) {
                NavigationBar {
                    TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if (tab.route == "bag" && Bag.count > 0) {
                                    BadgedBox(badge = { Badge { Text("${Bag.count}") } }) {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (isTab) ChatFab(onClick = { launchChat(context, ChatIntent.Open, entryPoint = "showcase_fab") })
        }
    ) { padding ->
        NavHost(nav, startDestination = "shop", modifier = Modifier.padding(padding)) {
            tabs(nav)
            composable("product/{code}") { entry ->
                ProductDetailScreen(
                    code = entry.arguments?.getString("code").orEmpty(),
                    onBack = { nav.popBackStack() },
                    onProductClick = { nav.navigate("product/$it") }
                )
            }
            composable("events") { CapturedEventsScreen(onBack = { nav.popBackStack() }) }
            composable("scenarios") { TestScenariosScreen(onBack = { nav.popBackStack() }) }
        }
    }
}

private fun NavGraphBuilder.tabs(nav: androidx.navigation.NavController) {
    composable("shop") { ShopScreen(onProductClick = { nav.navigate("product/$it") }) }
    composable("search") { SearchScreen(onProductClick = { nav.navigate("product/$it") }) }
    composable("bag") { BagScreen() }
    composable("profile") {
        ProfileScreen(onOpenEvents = { nav.navigate("events") }, onOpenScenarios = { nav.navigate("scenarios") })
    }
}
