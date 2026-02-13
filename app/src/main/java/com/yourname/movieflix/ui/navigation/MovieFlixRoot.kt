package com.yourname.movieflix.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.yourname.movieflix.ui.screen.home.HomeScreen
import com.yourname.movieflix.ui.screen.search.SearchScreen
import com.yourname.movieflix.ui.screen.details.DetailsScreen
import com.yourname.movieflix.ui.screen.comments.CommentsScreen
import com.yourname.movieflix.ui.screen.mylist.MyListScreen
import com.yourname.movieflix.ui.screen.auth.AuthScreen
@Composable
fun MovieFlixRoot() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenDetails = { id -> nav.navigate("${Routes.DETAILS}/$id") },
                onOpenSearch = { nav.navigate(Routes.SEARCH) },
                onOpenMyList = { nav.navigate(Routes.MYLIST) },
                onLogout = {
                    com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
                    nav.navigate(Routes.AUTH) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { nav.popBackStack() },
                onOpenDetails = { id -> nav.navigate("${Routes.DETAILS}/$id") }
            )
        }
        composable(
            route = "${Routes.DETAILS}/{movieId}",
            arguments = listOf(navArgument("movieId") { type = NavType.IntType })
        ) {
            DetailsScreen(
                onBack = { nav.popBackStack() },
                onOpenComments = { id -> nav.navigate("${Routes.COMMENTS}/$id") }
            )
        }

        composable(
            route = "${Routes.COMMENTS}/{movieId}",
            arguments = listOf(navArgument("movieId") { type = NavType.IntType })
        ) {
            CommentsScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.MYLIST) {
            MyListScreen(
                onBack = { nav.popBackStack() },
                onOpenDetails = { id -> nav.navigate("${Routes.DETAILS}/$id") }
            )
        }
        composable(Routes.AUTH) {
            AuthScreen(
                onLoggedIn = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }
    }
}
