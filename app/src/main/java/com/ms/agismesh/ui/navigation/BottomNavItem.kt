package com.ms.agismesh.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Contacts : BottomNavItem("contacts", "Nodes", Icons.Default.List)
    object Scanner : BottomNavItem("scanner", "Add", Icons.Default.Add)
    object Profile : BottomNavItem("profile", "Identity", Icons.Default.Person)
}