package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.navigation.Screen
import com.example.presentation.LuxeViewModel
import com.example.presentation.MainScreen
import com.example.presentation.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize LuxeRepository offline database and preferences cache
        com.example.repository.LuxeRepository.initialize(applicationContext)
        
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AuraAppNavigation()
                }
            }
        }
    }
}

@Composable
fun AuraAppNavigation() {
    val navController = rememberNavController()
    val viewModel: LuxeViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // 1. SPLASH SCREEN
        composable(Screen.Splash.route) {
            SplashScreen(onNavigateNext = { route ->
                navController.navigate(route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }

        // 2. ONBOARDING
        composable(Screen.Onboarding.route) {
            OnboardingScreen(onNavigateNext = { route ->
                navController.navigate(route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            })
        }

        // 3. AUTHENTICATION SALONS
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = viewModel,
                onNavigateNext = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onForgotPasswordClick = { navController.navigate(Screen.ForgotPassword.route) },
                onRegisterClick = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onSubmitRecovery = { /* Trigger Simulated Protocol */ }
            )
        }

        // 4. MAIN STORE CONTAINER (Home, Categories, Products, Search, Wishlist, Cart, Dashboard, Inbox)
        composable(Screen.Main.route) {
            MainScreen(
                viewModel = viewModel,
                onProductClick = { prod ->
                    viewModel.selectProduct(prod)
                    navController.navigate(Screen.ProductDetails.route)
                },
                onCheckoutClick = { navController.navigate(Screen.Checkout.route) },
                onNavigateTo = { screenRoute ->
                    navController.navigate(screenRoute)
                }
            )
        }

        // 5. PRODUCT DETAILS
        composable(Screen.ProductDetails.route) {
            ProductDetailsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 6. SECURE COURIER CHECKOUT
        composable(Screen.Checkout.route) {
            CheckoutScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onOrderPlaced = { refId ->
                    navController.navigate("${Screen.Checkout.route}_success/$refId") {
                        popUpTo(Screen.Checkout.route) { inclusive = true }
                    }
                }
            )
        }

        // 7. ORDER SECURED SUCCESS SCREEN
        composable(
            route = "${Screen.Checkout.route}_success/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: "ORD-AURA-8891"
            OrderSuccessScreen(
                orderId = orderId,
                onContinueClick = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }

        // 8. PROFILE EDI
        composable("profile") {
            EditProfileScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 9. ORDERS REGISTRY
        composable("orders") {
            OrdersScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 10. COMMUNICATIONS INBOX
        composable("notifications") {
            NotificationsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // 11. SECURITY SETTINGS
        composable("settings") {
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSupport = { route -> navController.navigate(route) }
            )
        }

        // 12. CONCIERGE FAQ HELP
        composable("faq") {
            FAQScreen(onNavigateBack = { navController.popBackStack() })
        }

        // 13. STYLE STYLISTS CONTACT
        composable("contact") {
            ContactScreen(onNavigateBack = { navController.popBackStack() })
        }

        // 14. BRAND BIOGRAPHY (ABOUT)
        composable("about") {
            AboutScreen(onNavigateBack = { navController.popBackStack() })
        }

        // 15. PRIVACY CHARTER
        composable("privacy") {
            PrivacyPolicyScreen(onNavigateBack = { navController.popBackStack() })
        }

        // 16. TERMS OF ACQUISITION
        composable("terms") {
            TermsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
