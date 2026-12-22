package com.example.beannbite.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.beannbite.R
import com.example.beannbite.navigation.Screen

private class Tab(val label: String, val route: String, val icon: Painter)

@Composable
fun BottomNavBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    val tabs = listOf(
        Tab("Home", Screen.Home.route, rememberVectorPainter(Icons.Default.Home)),
        Tab("Menu", Screen.Menu.route, painterResource(R.drawable.ic_cup)),
        Tab("Favorites", Screen.Favorites.route, rememberVectorPainter(Icons.Default.Favorite)),
        Tab("Orders", Screen.Orders.route, painterResource(R.drawable.ic_receipt)),
        Tab("Profile", Screen.Profile.route, rememberVectorPainter(Icons.Default.Person))
    )
    val colors = MaterialTheme.colorScheme
    NavigationBar(containerColor = colors.surface, tonalElevation = 0.dp) {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { if (currentRoute != tab.route) onNavigate(tab.route) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = {
                    Text(
                        tab.label, style = MaterialTheme.typography.labelSmall,
                        maxLines = 1, softWrap = false, overflow = TextOverflow.Visible
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onPrimary,
                    selectedTextColor = colors.onSurface,
                    indicatorColor = colors.primary,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant
                )
            )
        }
    }
}
