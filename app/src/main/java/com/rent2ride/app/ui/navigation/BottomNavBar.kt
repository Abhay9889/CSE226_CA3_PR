package com.rent2ride.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

data class BottomNavItem(val label: String, val icon: @Composable () -> Unit, val route: String, val matchPrefix: String)

@Composable
fun BottomNavBar(navController: NavController) {
    val items = listOf(
        BottomNavItem("Home", { Icon(Icons.Rounded.Home, contentDescription = "Home") }, Screen.Home.route, "home"),
        BottomNavItem("Fleet", { Icon(Icons.Rounded.DirectionsCar, contentDescription = "Fleet") }, Screen.Fleet.createRoute(), "fleet"),
        BottomNavItem("Bookings", { Icon(Icons.Rounded.CalendarMonth, contentDescription = "Bookings") }, Screen.MyBookings.route, "my_bookings"),
        BottomNavItem("Profile", { Icon(Icons.Rounded.Person, contentDescription = "Profile") }, Screen.Profile.route, "profile")
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""

    NavigationBar(tonalElevation = 4.dp) {
        items.forEach { item ->
            val selected = currentRoute == item.route || currentRoute.startsWith(item.matchPrefix)
            NavigationBarItem(
                icon = item.icon,
                label = { Text(item.label) },
                selected = selected,
                onClick = {
                    if (!selected) {
                        navController.navigate(item.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
