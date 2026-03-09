package com.vivek.movieapp.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.vivek.movieapp.ui.detail.MovieDetailScreen
import com.vivek.movieapp.ui.home.HomeScreen
import com.vivek.movieapp.ui.profile.ProfileScreen
import com.vivek.movieapp.ui.search.SearchScreen
import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object SearchRoute
@Serializable object ProfileRoute
@Serializable data class MovieDetailRoute(val movieId: Int)

@Composable
fun NavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        NavHost(
            navController = navController,
            startDestination = HomeRoute
        ) {
            composable<HomeRoute> {
                HomeScreen(navController = navController)
            }
            composable<SearchRoute> {
                SearchScreen(navController = navController)
            }
            composable<ProfileRoute> {
                ProfileScreen()
            }
            composable<MovieDetailRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<MovieDetailRoute>()
                MovieDetailScreen(navController = navController, movieId = route.movieId)
            }
        }
    }
}
