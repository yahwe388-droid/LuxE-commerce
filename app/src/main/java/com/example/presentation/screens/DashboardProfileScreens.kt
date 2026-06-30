@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.presentation.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.*
import com.example.models.NotificationItem
import com.example.models.Order
import com.example.models.OrderStatus
import com.example.presentation.LuxeViewModel
import com.example.ui.theme.*

// ==========================================
// 1. CUSTOMER DASHBOARD (PORTAL)
// ==========================================

@Composable
fun CustomerDashboardScreen(
    viewModel: LuxeViewModel,
    onNavigateTo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val userName by viewModel.userProfileName.collectAsState()
    val userTier by viewModel.userProfileTier.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    
    val unreadNotifications = notifications.filter { !it.isRead }.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen_layout"),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Elite Membership Card Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = LuxeBlack),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(LuxeBlack, LuxeMediumGray)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "✨ AURA ELITE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = LuxeGold,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = userName.uppercase(),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = LuxeWhite,
                                        fontWeight = FontWeight.Light,
                                        letterSpacing = 1.sp
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            // Gold Medallion Icon
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(LuxeGold.copy(alpha = 0.2f), CircleShape)
                                    .border(1.dp, LuxeGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("A", color = LuxeGold, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "MEMBERSHIP STATUS",
                                    style = MaterialTheme.typography.labelSmall.copy(color = LuxeLightGray.copy(alpha = 0.4f), letterSpacing = 1.sp)
                                )
                                Text(
                                    text = userTier,
                                    style = MaterialTheme.typography.titleMedium.copy(color = LuxeGold, fontWeight = FontWeight.Bold)
                                )
                            }
                            Text(
                                text = "EST. 2026",
                                style = MaterialTheme.typography.labelSmall.copy(color = LuxeLightGray.copy(alpha = 0.4f))
                            )
                        }
                    }
                }
            }
        }
        
        // Stats Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Past Transfers", style = MaterialTheme.typography.labelSmall.copy(color = LuxeMediumGray))
                        Text("${orders.size} Secures", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Active Alerts", style = MaterialTheme.typography.labelSmall.copy(color = LuxeMediumGray))
                        Text("$unreadNotifications Unread", style = MaterialTheme.typography.titleLarge.copy(color = LuxeGold, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
        
        // Navigation Options List
        item {
            Text(
                text = "PRIVATE ACCOUNT PROTOCOLS",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = LuxeMediumGray,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                ),
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        
        val options = listOf(
            Triple(Icons.Default.PersonOutline, "Edit Connoisseur Profile", "profile"),
            Triple(Icons.Default.History, "Secure past transfers & status", "orders"),
            Triple(Icons.Default.Inbox, "Encrypted Salon communications", "notifications"),
            Triple(Icons.Default.Settings, "Security preferences & simulations", "settings")
        )
        
        items(options) { opt ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateTo(opt.third) }
                    .testTag("dashboard_link_${opt.third}")
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = opt.first, contentDescription = null, tint = LuxeBlack)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = opt.second, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = LuxeMediumGray)
                }
            }
        }
    }
}

// ==========================================
// 2. EDIT PROFILE SCREEN
// ==========================================

@Composable
fun EditProfileScreen(
    viewModel: LuxeViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nameVal by viewModel.userProfileName.collectAsState()
    val emailVal by viewModel.userProfileEmail.collectAsState()
    val addressVal by viewModel.userProfileAddress.collectAsState()
    val phoneVal by viewModel.userProfilePhone.collectAsState()

    var name by remember(nameVal) { mutableStateOf(nameVal) }
    var email by remember(emailVal) { mutableStateOf(emailVal) }
    var address by remember(addressVal) { mutableStateOf(addressVal) }
    var phone by remember(phoneVal) { mutableStateOf(phoneVal) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CONNOISSEUR PROFILE", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("profile_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("profile_scaffold")
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(LuxeGold.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = LuxeGold, modifier = Modifier.size(40.dp))
                }
            }
            
            Text(
                text = "SECURE IDENTITY CREDENTIALS",
                style = MaterialTheme.typography.labelSmall.copy(color = LuxeMediumGray, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            LuxeTextField(
                value = name,
                onValueChange = { name = it },
                label = "LEGAL CONNOISSEUR NAME",
                testTag = "profile_name_input"
            )
            Spacer(modifier = Modifier.height(16.dp))
            LuxeTextField(
                value = email,
                onValueChange = { email = it },
                label = "SECURE PROTOCOL EMAIL",
                keyboardType = KeyboardType.Email,
                testTag = "profile_email_input"
            )
            Spacer(modifier = Modifier.height(16.dp))
            LuxeTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "BIOMETRIC CONTACT PHONE",
                keyboardType = KeyboardType.Phone,
                testTag = "profile_phone_input"
            )
            Spacer(modifier = Modifier.height(16.dp))
            LuxeTextField(
                value = address,
                onValueChange = { address = it },
                label = "VAULT SECURED SHIPMENT ADDRESS",
                testTag = "profile_address_input"
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            LuxeButton(
                text = "Apply Profile Changes",
                onClick = {
                    viewModel.saveProfile(name, email, address, phone)
                    androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "profile_save_button"
            )
        }
    }
}

// ==========================================
// 3. SECURE ORDERS SCREEN (TIMELINES)
// ==========================================

@Composable
fun OrdersScreen(
    viewModel: LuxeViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TRANSFERS REGISTRY", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("orders_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("orders_scaffold")
    ) { padding ->
        if (orders.isEmpty()) {
            EmptyState(
                title = "No Secured Transfers",
                message = "You have not authorized any vault transactions to this address.",
                icon = Icons.Default.History,
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .testTag("orders_list"),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(orders) { ord ->
                    OrderCardItem(order = ord)
                }
            }
        }
    }
}

@Composable
fun OrderCardItem(order: Order, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, LuxeLightGray),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = order.id, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(text = "Reserved on ${order.date}", style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray))
                }
                
                val statusColor = when(order.status) {
                    OrderStatus.PROCESSING -> LuxeGold
                    OrderStatus.SHIPPED -> LuxeRating
                    OrderStatus.DELIVERED -> LuxeSuccess
                    OrderStatus.CANCELLED -> LuxeError
                }
                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.status.name,
                        style = MaterialTheme.typography.labelSmall.copy(color = statusColor, fontWeight = FontWeight.Bold)
                    )
                }
            }
            
            Divider(modifier = Modifier.padding(vertical = 12.dp), color = LuxeLightGray.copy(alpha = 0.5f))
            
            // Purchased items brief
            order.items.forEach { cartItem ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(LuxeGold, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${cartItem.quantity} x ${cartItem.product.name} (${cartItem.selectedSize})",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transfer Authorized Value:",
                    style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray)
                )
                Text(
                    text = "$${String.format("%,.2f", order.totalAmount)}",
                    style = MaterialTheme.typography.titleMedium.copy(color = LuxeGold, fontWeight = FontWeight.Bold)
                )
            }
            
            if (order.trackingNumber != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LuxeBackgroundLight, RoundedCornerShape(4.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "UPS Tracking: ${order.trackingNumber}", style = MaterialTheme.typography.bodySmall.copy(color = LuxeBlack, fontWeight = FontWeight.Bold))
                    Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = LuxeGold, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

// ==========================================
// 4. NOTIFICATIONS SCREEN (INBOX)
// ==========================================

@Composable
fun NotificationsScreen(
    viewModel: LuxeViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notifications by viewModel.notifications.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ENCRYPTED INBOX", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("notifications_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.clearNotifications() }, modifier = Modifier.testTag("clear_notifications_button")) {
                        Text("CLEAR", color = LuxeGold, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("notifications_scaffold")
    ) { padding ->
        if (notifications.isEmpty()) {
            EmptyState(
                title = "Communications Crypt Vacant",
                message = "Encrypted transaction receipts, private previews, and concierge notes will materialize here.",
                icon = Icons.Default.MailOutline,
                modifier = Modifier.padding(padding),
                testTag = "notifications_empty_state"
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .testTag("notifications_list"),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 40.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifications) { item ->
                    NotificationRow(
                        item = item,
                        onMarkAsRead = { viewModel.markNotificationAsRead(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationRow(
    item: NotificationItem,
    onMarkAsRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (item.isRead) MaterialTheme.colorScheme.surface else LuxeGold.copy(alpha = 0.05f)
        ),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (item.isRead) LuxeLightGray else LuxeGold.copy(alpha = 0.3f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onMarkAsRead() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    if (!item.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(LuxeGold, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(text = item.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Text(text = item.date, style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = item.message, style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray))
        }
    }
}

// ==========================================
// 5. SECURITY SETTINGS SCREEN (SIMULATORS)
// ==========================================

@Composable
fun SettingsScreen(
    viewModel: LuxeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSupport: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    var biometricEnabled by remember { mutableStateOf(true) }
    var darkModeEnabled by remember { mutableStateOf(false) } // In a real app, tied to systemic theme state.
    
    val isOffline by viewModel.isOffline.collectAsState()
    val hasError by viewModel.hasError.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SECURITY PROTOCOLS", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("settings_scaffold")
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "COMMUNICATIONS & CODES",
                style = MaterialTheme.typography.labelSmall.copy(color = LuxeMediumGray, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            // Push Notification Slider
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Encrypted Communications", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                    Text("Receive priority preview updates.", style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray))
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = LuxeGold, checkedTrackColor = LuxeBlack)
                )
            }
            
            // Biometrics
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Biometric Encryption", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                    Text("Bypass access code via secure fingerprint scan.", style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray))
                }
                Switch(
                    checked = biometricEnabled,
                    onCheckedChange = { biometricEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = LuxeGold, checkedTrackColor = LuxeBlack)
                )
            }
            
            // Dark Theme
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Premium Dark Interface", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                    Text("Enforce eye-safe midnight black canvas.", style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray))
                }
                Switch(
                    checked = darkModeEnabled,
                    onCheckedChange = { darkModeEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = LuxeGold, checkedTrackColor = LuxeBlack)
                )
            }
            
            Divider(modifier = Modifier.padding(vertical = 24.dp), color = LuxeLightGray)
            
            // STATE DIAGNOSIS & SIMULATIONS
            Text(
                text = "NETWORK DIAGNOSTIC TOYBOX",
                style = MaterialTheme.typography.labelSmall.copy(color = LuxeMediumGray, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            // Simulate Offline state toggle
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Force Offline Simulation", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = LuxeGoldDark))
                    Text("Simulate loss of secure server connection.", style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray))
                }
                Switch(
                    checked = isOffline,
                    onCheckedChange = { viewModel.simulateNetworkOffline(it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = LuxeGold, checkedTrackColor = LuxeBlack),
                    modifier = Modifier.testTag("toggle_offline_sim")
                )
            }
            
            // Simulate Error state toggle
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Force Transaction Error", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = LuxeError))
                    Text("Trigger transaction malfunction feedback screens.", style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray))
                }
                Switch(
                    checked = hasError,
                    onCheckedChange = { viewModel.simulateErrorState(it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = LuxeError, checkedTrackColor = LuxeBlack),
                    modifier = Modifier.testTag("toggle_error_sim")
                )
            }
            
            Divider(modifier = Modifier.padding(vertical = 24.dp), color = LuxeLightGray)
            
            // SUPPORT & LEGAL LINKS
            Text(
                text = "CONCIERGE & SECURE LEGAL",
                style = MaterialTheme.typography.labelSmall.copy(color = LuxeMediumGray, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            val legalLinks = listOf(
                "Contact Private Stylists" to "contact",
                "Concierge FAQs" to "faq",
                "Aura Philosophy / About" to "about",
                "Privacy Shield Policy" to "privacy",
                "Terms of Allocation" to "terms"
            )
            
            legalLinks.forEach { link ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToSupport(link.second) }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = link.first, style = MaterialTheme.typography.bodyLarge)
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = LuxeMediumGray, modifier = Modifier.size(16.dp))
                }
                Divider(color = LuxeLightGray.copy(alpha = 0.5f))
            }
            
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
