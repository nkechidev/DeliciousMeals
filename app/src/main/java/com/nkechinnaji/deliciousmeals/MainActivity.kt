package com.nkechinnaji.deliciousmeals

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AbstractSavedStateViewModelFactory
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nkechinnaji.deliciousmeals.ui.detail.CategoryDetailScreen
import com.nkechinnaji.deliciousmeals.ui.detail.CategoryDetailViewModel
import com.nkechinnaji.deliciousmeals.ui.detail.DetailScreen
import com.nkechinnaji.deliciousmeals.ui.detail.DetailViewModel
import com.nkechinnaji.deliciousmeals.ui.home.HomeScreen
import com.nkechinnaji.deliciousmeals.ui.theme.DeliciousMealsTheme
import com.nkechinnaji.deliciousmeals.ui.welcome.WelcomeScreen

private fun <T : ViewModel> detailViewModelFactory(
    entry: NavBackStackEntry,
    create: (SavedStateHandle) -> T,
): AbstractSavedStateViewModelFactory =
    object : AbstractSavedStateViewModelFactory(entry, entry.arguments) {
        @Suppress("UNCHECKED_CAST")
        override fun <V : ViewModel> create(key: String, modelClass: Class<V>, handle: SavedStateHandle): V =
            create(handle) as V
    }

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeliciousMealsTheme {
                val navController = rememberNavController()
                Surface(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = "welcome",
                    ) {
                        composable("welcome") {
                            WelcomeScreen(
                                onExploreClick = { navController.navigate("home") },
                            )
                        }
                        composable("home") {
                            HomeScreen(
                                onMealClick = { mealId ->
                                    navController.navigate("detail/$mealId")
                                },
                                onCategoryClick = { category ->
                                    val name = category.strCategory.orEmpty()
                                    val encoded = java.net.URLEncoder.encode(name, "UTF-8")
                                    navController.navigate("category/$encoded")
                                },
                            )
                        }
                        composable(
                            route = "category/{categoryName}",
                            arguments = listOf(
                                navArgument("categoryName") { type = NavType.StringType },
                            ),
                        ) { backStackEntry ->
                            val viewModel: CategoryDetailViewModel = viewModel(
                                viewModelStoreOwner = backStackEntry,
                                factory = detailViewModelFactory(backStackEntry) { handle ->
                                    CategoryDetailViewModel(handle)
                                },
                            )
                            CategoryDetailScreen(
                                onBack = { navController.popBackStack() },
                                onMealClick = { mealId ->
                                    navController.navigate("detail/$mealId")
                                },
                                viewModel = viewModel,
                            )
                        }
                        composable(
                            route = "detail/{mealId}",
                            arguments = listOf(
                                navArgument("mealId") { type = NavType.StringType },
                            ),
                        ) { backStackEntry ->
                            val context = LocalContext.current

                            val viewModel: DetailViewModel = viewModel(
                                viewModelStoreOwner = backStackEntry,
                                factory = detailViewModelFactory(backStackEntry) { handle ->
                                    DetailViewModel(handle)
                                },
                            )
                            val uiState by viewModel.uiState.collectAsState()

                            fun tryEnterPipOrPop(youtubeUrl: String?) {
                                navController.popBackStack()
                                if (!youtubeUrl.isNullOrBlank()) {
                                    context.startActivity(
                                        Intent(context, VideoPipActivity::class.java)
                                            .putExtra(EXTRA_YOUTUBE_URL, youtubeUrl),
                                    )
                                }
                            }

                            BackHandler(onBack = { tryEnterPipOrPop(uiState.meal?.strYoutube) })

                            DetailScreen(
                                onBack = { tryEnterPipOrPop(uiState.meal?.strYoutube) },
                                viewModel = viewModel,
                            )
                        }
                    }
                }
            }
        }
    }
}
