package com.emotionaldiary.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.emotionaldiary.data.repository.DiaryRepository
import com.emotionaldiary.ui.compose.ComposeEntryScreen
import com.emotionaldiary.ui.compose.ComposeEntryViewModel
import com.emotionaldiary.ui.detail.DetailScreen
import com.emotionaldiary.ui.detail.DetailViewModel
import com.emotionaldiary.ui.home.HomeScreen
import com.emotionaldiary.ui.home.HomeViewModel

@Composable
fun DiaryNavHost(repository: DiaryRepository) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.Home,
    ) {
        composable(Routes.Home) {
            val vm: HomeViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>) = HomeViewModel(repository) as T
                },
            )
            HomeScreen(
                viewModel = vm,
                onNewEntry = { navController.navigate(Routes.Compose) },
                onOpenEntry = { id -> navController.navigate(Routes.detail(id)) },
            )
        }
        composable(Routes.Compose) {
            val vm: ComposeEntryViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>) =
                        ComposeEntryViewModel(repository) as T
                },
            )
            ComposeEntryScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onSavedNavigate = { id ->
                    navController.navigate(Routes.detail(id)) {
                        popUpTo(Routes.Compose) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = Routes.Detail,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { backStackEntry ->
            val id = checkNotNull(backStackEntry.arguments?.getString("id"))
            val vm: DetailViewModel = viewModel(
                key = id,
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>) =
                        DetailViewModel(repository, id) as T
                },
            )
            DetailScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
