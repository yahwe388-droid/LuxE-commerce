@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.presentation.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.components.*
import com.example.models.CartItem
import com.example.models.Order
import com.example.presentation.LuxeViewModel
import com.example.ui.theme.*

// ==========================================
// 1. SHOPPING BAG / CART SCREEN
// ==========================================

@Composable
fun ShoppingCartScreen(
    viewModel: LuxeViewModel,
    onCheckoutClick: () -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    
    val totalAmount = cartItems.sumOf { it.product.price * it.quantity }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("cart_screen_layout")
    ) {
        Text(
            text = "YOUR PRIVATE VAULT BAG",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Light,
                letterSpacing = 2.sp
            ),
            modifier = Modifier.padding(16.dp)
        )
        
        if (cartItems.isEmpty()) {
            EmptyState(
                title = "Vault Bag is Empty",
                message = "Acquire elite masterworks to fill your secure vault bag and proceed with bespoke transfers.",
                actionText = "Browse Creations",
                onActionClick = onExploreClick,
                icon = Icons.Outlined.ShoppingBag,
                testTag = "cart_empty_state"
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cart_items_list"),
                    contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(cartItems, key = { "${it.product.id}_${it.selectedColor}_${it.selectedSize}" }) { item ->
                        CartItemRow(
                            item = item,
                            onQuantityChange = { qty -> viewModel.updateCartItemQuantity(item, qty) },
                            onDeleteClick = { viewModel.removeFromCart(item) }
                        )
                    }
                }
                
                // Bottom Sticky Bill Board Summary
                Card(
                    colors = CardDefaults.cardColors(containerColor = LuxeBlack),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cart_summary_panel")
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .navigationBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ESTIMATED TOTAL",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = LuxeGoldLight,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )
                            Text(
                                text = "$${String.format("%,.2f", totalAmount)}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = LuxeGold,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Includes complimentary worldwide priority air logistics.",
                            style = MaterialTheme.typography.bodySmall.copy(color = LuxeLightGray.copy(alpha = 0.6f))
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        LuxeButton(
                            text = "PROCEED TO SECURE TRANSFERS",
                            onClick = onCheckoutClick,
                            isPrimary = false,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "cart_checkout_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    onQuantityChange: (Int) -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cart_item_row_${item.product.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image Thumbnail
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(item.product.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = item.product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Description Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Size: ${item.selectedSize}",
                        style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                try { Color(android.graphics.Color.parseColor(item.selectedColor)) } 
                                catch(e: Exception) { LuxeGold }
                            )
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "$${String.format("%,.2f", item.product.price)}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = LuxeGold, fontWeight = FontWeight.Bold)
                )
            }
            
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxHeight()
            ) {
                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier.size(36.dp).testTag("delete_item_button")
                ) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Remove item", tint = LuxeError)
                }
                Spacer(modifier = Modifier.height(12.dp))
                QuantitySelector(
                    quantity = item.quantity,
                    onQuantityChange = onQuantityChange,
                    modifier = Modifier.scaleItemQuantity()
                )
            }
        }
    }
}

// Compact helper
private fun Modifier.scaleItemQuantity() = this.height(30.dp).width(110.dp)

// ==========================================
// 2. CHECKOUT SCREEN (UI ONLY)
// ==========================================

@Composable
fun CheckoutScreen(
    viewModel: LuxeViewModel,
    onNavigateBack: () -> Unit,
    onOrderPlaced: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val totalAmount = cartItems.sumOf { it.product.price * it.quantity }
    
    val profileAddress by viewModel.userProfileAddress.collectAsState()
    val profileName by viewModel.userProfileName.collectAsState()

    var cardName by remember { mutableStateOf("ELEONORA VANCE") }
    var cardNumber by remember { mutableStateOf("•••• •••• •••• 9012") }
    var cardExpiry by remember { mutableStateOf("12 / 29") }
    var cardCvv by remember { mutableStateOf("•••") }
    
    var deliveryInstructions by remember { mutableStateOf("Hold at gatehouse with biometrics.") }
    
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SECURE COURIER TRANSFER", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("checkout_back_button")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Go back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        modifier = modifier.testTag("checkout_scaffold")
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Summary Header Card
            Card(
                colors = CardDefaults.cardColors(containerColor = LuxeBlack),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AURA VAULT TRANSFER",
                            style = MaterialTheme.typography.labelSmall.copy(color = LuxeGold, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        )
                        Text(
                            text = "SECURE PROTOCOLS ACTIVE",
                            style = MaterialTheme.typography.titleMedium.copy(color = LuxeWhite, fontWeight = FontWeight.Light, letterSpacing = 1.sp)
                        )
                    }
                    Text(
                        text = "$${String.format("%,.2f", totalAmount)}",
                        style = MaterialTheme.typography.headlineSmall.copy(color = LuxeGold, fontWeight = FontWeight.Bold)
                    )
                }
            }
            
            // Shipping Section
            Text(
                text = "1. COURIER DESTINATION",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, LuxeLightGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = profileName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = profileAddress, style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Priority air transit dispatch scheduled for 10:00 AM.", style = MaterialTheme.typography.bodySmall.copy(color = LuxeGoldDark, fontWeight = FontWeight.Bold))
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Payment form
            Text(
                text = "2. PRIVATE BILLING ENDPOINT",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            LuxeTextField(
                value = cardName,
                onValueChange = { cardName = it },
                label = "CARDHOLDER CONNOISSEUR NAME",
                testTag = "checkout_cardholder_name"
            )
            Spacer(modifier = Modifier.height(12.dp))
            LuxeTextField(
                value = cardNumber,
                onValueChange = { cardNumber = it },
                label = "SECURE CARD NUMBER",
                keyboardType = KeyboardType.Number,
                testTag = "checkout_card_number"
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LuxeTextField(
                    value = cardExpiry,
                    onValueChange = { cardExpiry = it },
                    label = "EXPIRY",
                    modifier = Modifier.weight(1f),
                    testTag = "checkout_expiry"
                )
                LuxeTextField(
                    value = cardCvv,
                    onValueChange = { cardCvv = it },
                    label = "CVV CODENAME",
                    modifier = Modifier.weight(1f),
                    testTag = "checkout_cvv"
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Special cargo notes
            Text(
                text = "3. VAULT HANDLING DIRECTIVES",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            LuxeTextField(
                value = deliveryInstructions,
                onValueChange = { deliveryInstructions = it },
                label = "CARGO HANDLING DIRECTIVES",
                placeholder = "E.g., hold at gatehouse, bypass buzzer...",
                testTag = "checkout_handling_directives"
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            val isProcessingPayment by viewModel.isProcessingPayment.collectAsState()
            var paymentErrorMessage by remember { mutableStateOf<String?>(null) }

            if (isProcessingPayment) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LuxeGold)
                }
            } else {
                if (paymentErrorMessage != null) {
                    Text(
                        text = paymentErrorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                LuxeButton(
                    text = "Authorize Transfer: $${String.format("%,.2f", totalAmount)}",
                    onClick = {
                        viewModel.checkoutWithStripe(
                            address = profileAddress,
                            onSuccess = { orderId -> onOrderPlaced(orderId) },
                            onFailure = { error -> paymentErrorMessage = error }
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "checkout_submit_button"
                )
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// ==========================================
// 3. SECURED SUCCESS STATE
// ==========================================

@Composable
fun OrderSuccessScreen(
    orderId: String,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxeBackgroundDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(LuxeGold.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = LuxeGold,
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "VAULT TRANSACT SECURED",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = LuxeWhite,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Your private allocation has been reserved in our Geneva catalog and dispatched to bespoke logistics coordinators.",
                style = MaterialTheme.typography.bodyMedium.copy(color = LuxeLightGray.copy(alpha = 0.7f)),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Card(
                colors = CardDefaults.cardColors(containerColor = LuxeDarkGray),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SECURE REFERENCE ID",
                        style = MaterialTheme.typography.labelSmall.copy(color = LuxeGold, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = orderId,
                        style = MaterialTheme.typography.titleMedium.copy(color = LuxeWhite, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                        modifier = Modifier.testTag("success_order_id")
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "COMPLIMENTARY OVERNIGHT",
                        style = MaterialTheme.typography.labelSmall.copy(color = LuxeLightGray.copy(alpha = 0.5f), letterSpacing = 1.sp)
                    )
                    Text(
                        text = "Estimated delivery tomorrow by 12:00 PM.",
                        style = MaterialTheme.typography.bodySmall.copy(color = LuxeWhite),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
            
            LuxeButton(
                text = "Continue Exploring",
                onClick = onContinueClick,
                isPrimary = false,
                modifier = Modifier.widthIn(min = 250.dp),
                testTag = "success_continue_button"
            )
        }
    }
}
