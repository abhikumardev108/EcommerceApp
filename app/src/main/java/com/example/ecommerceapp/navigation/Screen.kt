package com.example.ecommerceapp.navigation

sealed class Screen(val route: String) {

    data object PostListScreen : Screen(route = "post_list")

    data object FullDetailsScreen : Screen(route = "details_screen/{postId}")

    data object CartScreen: Screen(route = "cart_screen")
}