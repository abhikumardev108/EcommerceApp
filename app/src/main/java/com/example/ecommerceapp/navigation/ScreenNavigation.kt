package com.example.ecommerceapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ecommerceapp.api.RetrofitInstance
import com.example.ecommerceapp.roomdb.ProductDatabase
import com.example.ecommerceapp.view.CartScreen
import com.example.ecommerceapp.view.FullDetailsScreen
import com.example.ecommerceapp.view.PostListScreen
import com.example.ecommerceapp.viewmodel.CartViewModel
import com.example.ecommerceapp.viewmodel.PostViewModel


@Composable
fun NavGraph() {

    val navHostController = rememberNavController()

    val applicationContext = LocalContext.current
    val database = ProductDatabase.getInstance(context = applicationContext)

    val apiService = RetrofitInstance.apiService
    val postViewModelFactory = PostViewModel.provideFactory(apiService)

    val postViewModelInstance: PostViewModel = viewModel(
        factory = postViewModelFactory
    )

    // we are using here a Factory to inject the DAO into CartViewModel
    val sharedCartViewModel: CartViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CartViewModel(productDao = database.productDao) as T
            }
        }
    )


    NavHost(
        navController = navHostController,
        startDestination = Screen.PostListScreen.route
    ) {
        composable(Screen.PostListScreen.route) {

            PostListScreen(
                cartViewModel = sharedCartViewModel,
                navHostController = navHostController,
                postViewModel = postViewModelInstance
            )
        }


        composable(
            route = Screen.FullDetailsScreen.route,
            arguments = listOf(
                navArgument("postId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val postId = backStackEntry.arguments?.getInt("postId") ?: -1

            val postViewModelInstance: PostViewModel = viewModel(
                factory = postViewModelFactory
            )

            FullDetailsScreen(
                navHostController = navHostController,
                postId = postId,
                postViewModel = postViewModelInstance
            )
        }

        composable(Screen.CartScreen.route) {
            CartScreen(
                navHostController = navHostController,
                cartViewModel = sharedCartViewModel
            )
        }

    }
}