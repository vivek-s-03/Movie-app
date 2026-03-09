package com.vivek.movieapp

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vivek.movieapp.ui.navigation.BottomNavBar
import com.vivek.movieapp.ui.navigation.HomeRoute
import com.vivek.movieapp.ui.navigation.MovieDetailRoute
import com.vivek.movieapp.ui.navigation.NavGraph
import com.vivek.movieapp.ui.navigation.ProfileRoute
import com.vivek.movieapp.ui.navigation.SearchRoute
import com.vivek.movieapp.ui.theme.MovieAppTheme

@Composable
fun App() {
    MovieAppTheme {
        val navController = rememberNavController()
        val currentEntry by navController.currentBackStackEntryAsState()
        val currentDestination = currentEntry?.destination

        // Show bottom bar only on main tabs, not on detail screens
        val showBottomBar = currentDestination?.let { dest ->
            dest.hasRoute(HomeRoute::class) ||
                dest.hasRoute(SearchRoute::class) ||
                dest.hasRoute(ProfileRoute::class)
        } ?: true

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    BottomNavBar(navController = navController)
                }
            }
        ) { innerPadding ->
            NavGraph(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
