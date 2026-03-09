package com.vivek.movieapp.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import com.vivek.movieapp.R

data class BottomNavItem(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val route: Any
)

val bottomNavItems = listOf(
    BottomNavItem(R.string.nav_home, Icons.Default.Home, HomeRoute),
    BottomNavItem(R.string.nav_search, Icons.Default.Search, SearchRoute),
    BottomNavItem(R.string.nav_profile, Icons.Default.Person, ProfileRoute),
)

@Composable
fun BottomNavBar(navController: NavController) {
    val currentEntry = navController.currentBackStackEntryAsState().value
    val currentDestination = currentEntry?.destination

    NavigationBar {
        bottomNavItems.forEach { item ->
            val label = stringResource(item.labelRes)
            val selected = currentDestination?.hasRoute(item.route::class) == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        navController.navigate(item.route) {
                            popUpTo(HomeRoute) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(imageVector = item.icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}
