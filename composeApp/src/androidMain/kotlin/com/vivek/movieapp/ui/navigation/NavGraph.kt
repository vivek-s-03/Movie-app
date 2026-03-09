package com.vivek.movieapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.vivek.movieapp.ui.detail.MovieDetailScreen
import com.vivek.movieapp.ui.list.MovieListScreen
import kotlinx.serialization.Serializable

@Serializable
object MovieListRoute

@Serializable
data class MovieDetailRoute(val movieId: Int)

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = MovieListRoute
    ) {
        composable<MovieListRoute> {
            MovieListScreen(navController = navController)
        }
        composable<MovieDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<MovieDetailRoute>()
            MovieDetailScreen(navController = navController, movieId = route.movieId)
        }
    }
}
