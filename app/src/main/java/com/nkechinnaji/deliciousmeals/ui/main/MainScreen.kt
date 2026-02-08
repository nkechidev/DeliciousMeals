package com.nkechinnaji.deliciousmeals.ui.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.nkechinnaji.deliciousmeals.ui.favorites.FavoritesScreen
import com.nkechinnaji.deliciousmeals.ui.home.HomeScreen
import com.nkechinnaji.deliciousmeals.ui.home.HomeViewModel
import com.nkechinnaji.deliciousmeals.ui.settings.SettingsScreen
import androidx.lifecycle.viewmodel.compose.viewModel

private sealed class BottomTab(
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
) {
    data object Home : BottomTab("Home", Icons.Filled.Home)
    data object Favorites : BottomTab("Favorites", Icons.Outlined.FavoriteBorder)
    data object Settings : BottomTab("Settings", Icons.Outlined.Settings)
}

private val bottomTabs = listOf(
    BottomTab.Home,
    BottomTab.Favorites,
    BottomTab.Settings,
)

@Composable
fun MainScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = viewModel(),
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                bottomTabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        icon = {
                            Icon(
                                imageVector = if (selectedTabIndex == index) tab.selectedIcon else tab.icon,
                                contentDescription = tab.title,
                            )
                        },
                        label = { Text(tab.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                    )
                }
            }
        },
    ) { paddingValues ->
        when (selectedTabIndex) {
            0 -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                HomeScreen(
                    onMealClick = { mealId -> navController.navigate("detail/$mealId") },
                    onCategoryClick = { category ->
                        val name = category.strCategory.orEmpty()
                        val encoded = java.net.URLEncoder.encode(name, "UTF-8")
                        navController.navigate("category/$encoded")
                    },
                    viewModel = homeViewModel,
                )
            }
            1 -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                FavoritesScreen()
            }
            2 -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                SettingsScreen()
            }
        }
    }
}
