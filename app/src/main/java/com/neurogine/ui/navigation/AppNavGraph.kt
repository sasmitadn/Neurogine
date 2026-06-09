package com.neurogine.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.neurogine.ui.screen.add.AddTransactionScreen
import com.neurogine.ui.screen.add.AddTransactionViewModel
import com.neurogine.ui.screen.home.HomeScreen
import com.neurogine.ui.screen.home.HomeViewModel

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            val homeViewModel: HomeViewModel = viewModel()
            val state by homeViewModel.uiState.collectAsState()
            HomeScreen(
                data = state.filteredList,
                isLoading = state.isLoading,
                onRefresh = {
                    homeViewModel.load()
                },
                onSearchQueryChanged = {
                    homeViewModel.setSearchQuery(it)
                },
                onBackPress = {
                    navController.popBackStack()
                },
                onAddClick = {
                    navController.navigate("add")
                },
                onDateRangeSelected = { startMillis, endMillis ->
                    homeViewModel.setDateFilter(startMillis, endMillis)
                },
                onDelete = {
                    homeViewModel.delete(it)
                }
            )
        }
        composable("add") {
            val viewModel: AddTransactionViewModel = viewModel()
            AddTransactionScreen(
                viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSuccess = {
                    navController.popBackStack()
                }
            )
        }
    }
}