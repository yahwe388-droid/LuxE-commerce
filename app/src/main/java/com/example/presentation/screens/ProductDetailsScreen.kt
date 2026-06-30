package com.example.presentation.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.components.LuxeButton
import com.example.components.QuantitySelector
import com.example.components.RatingWidget
import com.example.models.Product
import com.example.presentation.LuxeViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ProductDetailsScreen(
    viewModel: LuxeViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val product by viewModel.selectedProduct.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    
    if (product == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No item loaded.")
        }
        return
    }

    val item = product!!
    val isWishlisted = wishlistIds.contains(item.id)
    
    var selectedColor by remember(item) { mutableStateOf(item.colors.firstOrNull() ?: "#0F0F0F") }
    var selectedSize by remember(item) { mutableStateOf(item.sizes.firstOrNull() ?: "Standard") }
    var quantity by remember(item) { mutableStateOf(1) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Product Hero Image Gallery Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(item.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Overlay Top Bar controls (Safe Area compliant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        colors = IconButtonDefaults.iconButtonColors(containerColor = LuxeWhite.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("details_back_button")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = LuxeBlack)
                    }
                    
                    IconButton(
                        onClick = { viewModel.toggleWishlist(item.id) },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = LuxeWhite.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("details_wishlist_button")
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isWishlisted) LuxeError else LuxeBlack
                        )
                    }
                }
            }

            // Product Details Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Category & Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.category.uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = LuxeGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    )
                    
                    if (item.isNew) {
                        Text(
                            text = "ATELIER SELECTION",
                            style = MaterialTheme.typography.labelSmall.copy(color = LuxeWhite, fontWeight = FontWeight.Bold),
                            modifier = Modifier
                                .background(LuxeBlack, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Title
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Light,
                        letterSpacing = 1.sp
                    ),
                    modifier = Modifier.testTag("details_product_title")
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Price & Rating Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$${String.format("%,.2f", item.price)}",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = LuxeGold,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        if (item.oldPrice != null) {
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "$${String.format("%,.2f", item.oldPrice)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = TextDecoration.LineThrough,
                                    color = LuxeMediumGray
                                )
                            )
                        }
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RatingWidget(rating = item.rating)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${item.reviewCount} reviews)",
                            style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray)
                        )
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 20.dp), color = LuxeLightGray)
                
                // Narrative Description
                Text(
                    text = "THE CREATION STORY",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                        lineHeight = 24.sp
                    )
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Specifications list
                Text(
                    text = "ATELIER SPECIFICATIONS",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                item.details.forEach { spec ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(LuxeGold, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = spec,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 24.dp), color = LuxeLightGray)
                
                // Color selector
                Text(
                    text = "SELECT COLOR EDITION",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    item.colors.forEach { colString ->
                        // parse simple color or default to gold
                        val resolvedColor = try { Color(android.graphics.Color.parseColor(colString)) } catch(e: Exception) { LuxeGold }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .border(
                                    BorderStroke(
                                        if (selectedColor == colString) 2.dp else 1.dp,
                                        if (selectedColor == colString) LuxeGold else LuxeLightGray
                                    ),
                                    CircleShape
                                )
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(resolvedColor)
                                .clickable { selectedColor = colString }
                                .testTag("color_option_$colString")
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Size selectors
                Text(
                    text = "SELECT PROPORTIONS",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item.sizes.forEach { size ->
                        Box(
                            modifier = Modifier
                                .border(
                                    BorderStroke(
                                        if (selectedSize == size) 1.dp else 1.dp,
                                        if (selectedSize == size) LuxeGold else LuxeLightGray
                                    ),
                                    RoundedCornerShape(8.dp)
                                )
                                .background(
                                    if (selectedSize == size) LuxeBlack else LuxeWhite,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedSize = size }
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                                .testTag("size_option_$size"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = size,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (selectedSize == size) LuxeWhite else LuxeBlack,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 24.dp), color = LuxeLightGray)
                
                // Quantity and Cart buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "QUANTITY",
                            style = MaterialTheme.typography.labelSmall.copy(color = LuxeMediumGray, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        QuantitySelector(
                            quantity = quantity,
                            onQuantityChange = { quantity = it }
                        )
                    }
                    
                    LuxeButton(
                        text = "Add to Private Safe",
                        onClick = {
                            viewModel.addToCart(item, quantity, selectedColor, selectedSize)
                            // Simulate success feedback
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Added $quantity x ${item.name} to your Private Safe."
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 24.dp),
                        testTag = "add_to_cart_button"
                    )
                }
                
                Divider(modifier = Modifier.padding(vertical = 24.dp), color = LuxeLightGray)

                // Reviews List Header
                Text(
                    text = "CONNOISSEUR FEEDBACK (${item.reviews.size})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                item.reviews.forEach { rev ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rev.userName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = rev.date,
                                style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Row {
                                for (i in 1..5) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (i <= rev.rating) LuxeGold else LuxeLightGray,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            if (rev.verifiedPurchase) {
                                Text(
                                    text = "VERIFIED PURCHASER",
                                    style = MaterialTheme.typography.labelSmall.copy(color = LuxeGoldDark, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = rev.comment,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = LuxeLightGray.copy(alpha = 0.5f))
                    }
                }
                
                Spacer(modifier = Modifier.height(100.dp)) // Padding for bottom navbar overlay spacing
            }
        }
        
        // Host for success feedback
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
                .padding(horizontal = 16.dp),
            snackbar = { data ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = LuxeBlack),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.bodyMedium.copy(color = LuxeWhite)
                        )
                        Text(
                            text = "DISMISS",
                            style = MaterialTheme.typography.labelSmall.copy(color = LuxeGold, fontWeight = FontWeight.Bold),
                            modifier = Modifier.clickable { data.dismiss() }
                        )
                    }
                }
            }
        )
    }
}
