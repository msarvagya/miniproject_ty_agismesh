package com.ms.agismesh.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ms.agismesh.ui.contacts.ContactsViewModel
import com.ms.agismesh.ui.screens.ChatScreen
import com.ms.agismesh.ui.screens.ContactScannerScreen
import com.ms.agismesh.ui.screens.ContactsListScreen
import com.ms.agismesh.ui.screens.ProfileScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        BottomNavItem.Contacts,
        BottomNavItem.Scanner,
        BottomNavItem.Profile
    )

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Contacts.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Contacts.route) {
                ContactsListScreen(onNavigateToChat = { navController.navigate("chat/$it") })
            }
            composable(BottomNavItem.Scanner.route) {
                val viewModel: ContactsViewModel = hiltViewModel()
                ContactScannerScreen(
                    onContactScanned = { contactId ->
                        viewModel.handleScannedData(contactId) {
                            navController.navigate(BottomNavItem.Contacts.route) {
                                popUpTo(BottomNavItem.Contacts.route) { inclusive = true }
                            }
                        }
                    }
                )
            }
            composable(BottomNavItem.Profile.route) {
                ProfileScreen()
            }
            composable(
                route = "chat/{contactId}",
                arguments = listOf(navArgument("contactId") { type = NavType.StringType })
            ) {
                ChatScreen()
            }
        }
    }
}