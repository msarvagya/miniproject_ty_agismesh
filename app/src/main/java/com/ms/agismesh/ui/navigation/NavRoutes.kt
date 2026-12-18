package com.ms.agismesh.ui.navigation

sealed class NavRoutes(val route: String, val title: String) {
    object Message : NavRoutes("message", "Chat")
    object AddMember : NavRoutes("add_member", "Add Member")
}
