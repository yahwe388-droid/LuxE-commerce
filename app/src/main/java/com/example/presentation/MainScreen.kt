package com.example.presentation

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.OfflineScreen
import com.example.components.ErrorState
import com.example.models.Category
import com.example.models.Product
import com.example.navigation.Tab
import com.example.presentation.screens.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: LuxeViewModel,
    onProductClick: (Product) -> Unit,
    onCheckoutClick: () -> Unit,
    onNavigateTo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Collect simulated states
    val isOffline by viewModel.isOffline.collectAsState()
    val hasError by viewModel.hasError.collectAsState()
    
    // Collect dynamic cart items count
    val cartItems by viewModel.cartItems.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    
    val totalCartCount = cartItems.sumOf { it.quantity }
    val unreadNotifications = notifications.count { !it.isRead }

    // Navigation Tab state
    var selectedTab by remember { mutableStateOf<Tab>(Tab.Home) }

    // Width class detection
    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 600

    // Offline and Error checks
    if (isOffline) {
        OfflineScreen(
            onRetry = { viewModel.simulateNetworkOffline(false) }
        )
        return
    }

    if (hasError) {
        ErrorState(
            message = "An encrypted transaction block failed verification on server ledger. Code [ERR-8812].",
            onRetry = { viewModel.simulateErrorState(false) }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = "✨ A U R A",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Light,
                                letterSpacing = 3.sp,
                                color = LuxeBlack
                            )
                        )
                    }
                },
                actions = {
                    // Quick search action
                    IconButton(
                        onClick = { selectedTab = Tab.Search },
                        modifier = Modifier.testTag("appbar_search_shortcut")
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = LuxeBlack)
                    }
                    
                    // Cart status quick badge
                    Box(
                        modifier = Modifier
                            .clickable { selectedTab = Tab.Cart }
                            .padding(8.dp)
                            .testTag("appbar_cart_shortcut"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingBag,
                            contentDescription = "Shopping Bag",
                            tint = LuxeBlack
                        )
                        if (totalCartCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.TopEnd)
                                    .background(LuxeGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = totalCartCount.toString(),
                                    fontSize = 9.sp,
                                    color = LuxeBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    // Inbox notification shortcut
                    Box(
                        modifier = Modifier
                            .clickable { selectedTab = Tab.Notifications }
                            .padding(8.dp)
                            .testTag("appbar_inbox_shortcut"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Mail,
                            contentDescription = "Inbox Notifications",
                            tint = LuxeBlack
                        )
                        if (unreadNotifications > 0) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .align(Alignment.TopEnd)
                                    .background(LuxeError, CircleShape)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            // Only show standard bottom bar on narrow layouts
            if (!isWideScreen) {
                LuxeBottomNavigationBar(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    cartCount = totalCartCount,
                    inboxCount = unreadNotifications
                )
            }
        },
        modifier = modifier.testTag("main_scaffold")
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Persistent side rail on tablet or desktop layouts
            if (isWideScreen) {
                LuxeNavigationRail(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    cartCount = totalCartCount,
                    inboxCount = unreadNotifications
                )
                VerticalDivider(color = LuxeLightGray)
            }

            // Central Page Content Box with animation transitions
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    label = "tab_transition"
                ) { targetTab ->
                    when (targetTab) {
                        Tab.Home -> HomeScreen(
                            viewModel = viewModel,
                            onProductClick = onProductClick,
                            onCategoryClick = { cat ->
                                viewModel.selectCategory(cat.name)
                                selectedTab = Tab.Products
                            },
                            onViewAllClick = {
                                viewModel.resetFilters()
                                selectedTab = Tab.Products
                            }
                        )
                        Tab.Categories -> CategoriesScreen(
                            viewModel = viewModel,
                            onCategoryClick = { cat ->
                                viewModel.selectCategory(cat.name)
                                selectedTab = Tab.Products
                            }
                        )
                        Tab.Products -> ProductsCatalogScreen(
                            viewModel = viewModel,
                            onProductClick = onProductClick
                        )
                        Tab.Search -> SearchScreen(
                            viewModel = viewModel,
                            onProductClick = onProductClick
                        )
                        Tab.Wishlist -> WishlistScreen(
                            viewModel = viewModel,
                            onProductClick = onProductClick
                        )
                        Tab.Cart -> ShoppingCartScreen(
                            viewModel = viewModel,
                            onCheckoutClick = onCheckoutClick,
                            onExploreClick = { selectedTab = Tab.Products }
                        )
                        Tab.Dashboard -> CustomerDashboardScreen(
                            viewModel = viewModel,
                            onNavigateTo = onNavigateTo
                        )
                        Tab.Notifications -> NotificationsScreen(
                            viewModel = viewModel,
                            onNavigateBack = { selectedTab = Tab.Dashboard }
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// PORTRAIT NAVIGATION (BOTTOM BAR)
// ==========================================

@Composable
fun LuxeBottomNavigationBar(
    selectedTab: Tab,
    onTabSelected: (Tab) -> Unit,
    cartCount: Int,
    inboxCount: Int
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.background,
        tonalElevation = 8.dp,
        modifier = Modifier
            .navigationBarsPadding()
            .testTag("luxe_bottom_nav_bar")
    ) {
        val items = listOf(
            Tab.Home to Icons.Default.Home,
            Tab.Categories to Icons.Default.GridOn,
            Tab.Products to Icons.Default.FormatListBulleted,
            Tab.Wishlist to Icons.Default.Favorite,
            Tab.Dashboard to Icons.Default.Person
        )

        items.forEach { pair ->
            val tab = pair.first
            val isSelected = selectedTab == tab
            
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Box {
                        Icon(
                            imageVector = pair.second,
                            contentDescription = tab.title,
                            tint = if (isSelected) LuxeGold else LuxeBlack.copy(alpha = 0.6f)
                        )
                        if (tab == Tab.Cart && cartCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(LuxeGold, CircleShape)
                                    .align(Alignment.TopEnd),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = cartCount.toString(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = LuxeBlack)
                            }
                        }
                    }
                },
                label = {
                    Text(
                        text = tab.title.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            letterSpacing = 0.5.sp,
                            color = if (isSelected) LuxeGold else LuxeBlack.copy(alpha = 0.6f)
                        )
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = LuxeBlack.copy(alpha = 0.05f)
                ),
                modifier = Modifier.testTag("bottom_nav_tab_${tab.route}")
            )
        }
    }
}

// ==========================================
// LANDSCAPE / WIDE SCREEN NAVIGATION (RAIL)
// ==========================================

@Composable
fun LuxeNavigationRail(
    selectedTab: Tab,
    onTabSelected: (Tab) -> Unit,
    cartCount: Int,
    inboxCount: Int
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.background,
        header = {
            Icon(
                imageVector = Icons.Default.Stars,
                contentDescription = null,
                tint = LuxeGold,
                modifier = Modifier
                    .size(40.dp)
                    .padding(vertical = 12.dp)
            )
        },
        modifier = Modifier
            .fillMaxHeight()
            .testTag("luxe_navigation_rail")
    ) {
        val items = listOf(
            Tab.Home to Icons.Default.Home,
            Tab.Categories to Icons.Default.GridOn,
            Tab.Products to Icons.Default.FormatListBulleted,
            Tab.Wishlist to Icons.Default.Favorite,
            Tab.Dashboard to Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(24.dp))

        items.forEach { pair ->
            val tab = pair.first
            val isSelected = selectedTab == tab
            
            NavigationRailItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Box {
                        Icon(
                            imageVector = pair.second,
                            contentDescription = tab.title,
                            tint = if (isSelected) LuxeGold else LuxeBlack.copy(alpha = 0.6f)
                        )
                        if (tab == Tab.Cart && cartCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(LuxeGold, CircleShape)
                                    .align(Alignment.TopEnd),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = cartCount.toString(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = LuxeBlack)
                            }
                        }
                    }
                },
                label = {
                    Text(
                        text = tab.title.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            letterSpacing = 0.5.sp,
                            color = if (isSelected) LuxeGold else LuxeBlack.copy(alpha = 0.6f)
                        )
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    indicatorColor = LuxeBlack.copy(alpha = 0.05f)
                ),
                modifier = Modifier.testTag("nav_rail_tab_${tab.route}")
            )
        }
    }
}
