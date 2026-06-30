package com.example.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    
    // Main Container hosting the Adaptive Layout navigation system
    object Main : Screen("main")
    
    // Full Screen Details and Actions
    object ProductDetails : Screen("product_details")
    object Checkout : Screen("checkout")
    object Profile : Screen("profile")
    
    // Secondary Information and Support Screens
    object FAQ : Screen("faq")
    object Contact : Screen("contact")
    object About : Screen("about")
    object Privacy : Screen("privacy")
    object Terms : Screen("terms")
}

// Bottom bar / Rail main tabs
sealed class Tab(val route: String, val title: String) {
    object Home : Tab("home", "Home")
    object Categories : Tab("categories", "Categories")
    object Products : Tab("products", "Catalog")
    object Search : Tab("search", "Search")
    object Wishlist : Tab("wishlist", "Wishlist")
    object Cart : Tab("cart", "Cart")
    object Dashboard : Tab("dashboard", "Dashboard")
    object Notifications : Tab("notifications", "Inbox")
}
