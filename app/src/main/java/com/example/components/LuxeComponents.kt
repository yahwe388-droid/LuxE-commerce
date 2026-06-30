package com.example.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.models.Category
import com.example.models.Product
import com.example.ui.theme.*

// ==========================================
// 1. BUTTONS
// ==========================================

@Composable
fun LuxeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPrimary: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "luxe_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPrimary) LuxeBlack else LuxeGold,
            contentColor = if (isPrimary) LuxeWhite else LuxeBlack,
            disabledContainerColor = LuxeMediumGray,
            disabledContentColor = LuxeLightGray
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = modifier
            .testTag(testTag)
            .heightIn(min = 48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            )
        }
    }
}

@Composable
fun LuxeOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "luxe_outlined_button"
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = LuxeBlack
        ),
        border = BorderStroke(1.dp, LuxeBlack),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = modifier
            .testTag(testTag)
            .heightIn(min = 48.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                letterSpacing = 1.5.sp
            )
        )
    }
}

// ==========================================
// 2. TEXT FIELDS & PASSWORD FIELDS
// ==========================================

@Composable
fun LuxeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String = "luxe_text_field"
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 1.sp)) },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = leadingIcon?.let {
            { Icon(imageVector = it, contentDescription = null, tint = LuxeBlack) }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LuxeGold,
            unfocusedBorderColor = LuxeLightGray,
            focusedLabelColor = LuxeGold,
            unfocusedLabelColor = LuxeMediumGray,
            cursorColor = LuxeGold
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
fun LuxePasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    testTag: String = "luxe_password_field"
) {
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 1.sp)) },
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordTransformation,
        leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = LuxeBlack) },
        trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    tint = LuxeMediumGray
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LuxeGold,
            unfocusedBorderColor = LuxeLightGray,
            focusedLabelColor = LuxeGold,
            unfocusedLabelColor = LuxeMediumGray,
            cursorColor = LuxeGold
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

private object PasswordTransformation : VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString): TransformedText {
        return PasswordVisualTransformation('•').filter(text)
    }
}

// ==========================================
// 3. SEARCH BAR
// ==========================================

@Composable
fun LuxeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search exquisite collection...",
    testTag: String = "luxe_search_bar"
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon", tint = LuxeBlack) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search", tint = LuxeBlack)
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LuxeGold,
                unfocusedBorderColor = LuxeLightGray,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            modifier = Modifier
                .weight(1f)
                .testTag(testTag)
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onFilterClick,
            modifier = Modifier
                .size(52.dp)
                .border(1.dp, LuxeLightGray, RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .testTag("filter_icon_button")
        ) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = "Filter parameters",
                tint = LuxeBlack
            )
        }
    }
}

// ==========================================
// 4. PRODUCT CARD
// ==========================================

@Composable
fun ProductCard(
    product: Product,
    onProductClick: (Product) -> Unit,
    onWishlistToggle: (Product) -> Unit,
    isWishlisted: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = "product_card"
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onProductClick(product) }
            .testTag("${testTag}_${product.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                // Image Loading
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(product.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box {
                        if (product.isNew) {
                            Text(
                                text = "NEW",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier
                                    .background(LuxeGold, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        } else if (product.isTrending) {
                            Text(
                                text = "TRENDING",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = LuxeWhite
                                ),
                                modifier = Modifier
                                    .background(LuxeBlack, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    
                    // Wishlist Button
                    IconButton(
                        onClick = { onWishlistToggle(product) },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = LuxeWhite.copy(alpha = 0.9f)
                        ),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Toggle wishlist",
                            tint = if (isWishlisted) LuxeError else LuxeBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = product.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = LuxeGoldDark,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$${String.format("%,.2f", product.price)}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = LuxeGold,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        if (product.oldPrice != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$${String.format("%,.2f", product.oldPrice)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = TextDecoration.LineThrough,
                                    color = LuxeMediumGray
                                )
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = LuxeRating,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = product.rating.toString(),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. CATEGORY CARD
// ==========================================

@Composable
fun CategoryCard(
    category: Category,
    onCategoryClick: (Category) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "category_card"
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clickable { onCategoryClick(category) }
            .testTag("${testTag}_${category.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(category.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = category.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Premium dark scrim overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                LuxeBlack.copy(alpha = 0.85f),
                                Color.Transparent
                            )
                        )
                    )
            )
            
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = category.name.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = LuxeWhite,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${category.itemCount} PIECES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = LuxeGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
    }
}

// ==========================================
// 6. IMAGE CAROUSEL
// ==========================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ImageCarousel(
    banners: List<Pair<String, String>>, // Pair(ImageURL, Title/Promotion)
    onBannerClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onBannerClick(page) }
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(banners[page].first)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Linear gradient scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    LuxeBlack.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Text(
                        text = "AURA EXCLUSIVE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = LuxeGold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = banners[page].second,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = LuxeWhite,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }
            }
        }
        
        // Pager Indicators
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            banners.forEachIndexed { index, _ ->
                Box(
                    modifier = Modifier
                        .size(if (pagerState.currentPage == index) 16.dp else 6.dp, 6.dp)
                        .clip(CircleShape)
                        .background(if (pagerState.currentPage == index) LuxeGold else LuxeWhite.copy(alpha = 0.5f))
                )
            }
        }
    }
}

// ==========================================
// 7. RATING WIDGET
// ==========================================

@Composable
fun RatingWidget(
    rating: Double,
    maxStars: Int = 5,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        val filledStars = rating.toInt()
        val hasHalfStar = (rating - filledStars) >= 0.5

        for (i in 1..maxStars) {
            Icon(
                imageVector = when {
                    i <= filledStars -> Icons.Default.Star
                    i == filledStars + 1 && hasHalfStar -> Icons.Default.StarHalf
                    else -> Icons.Default.StarOutline
                },
                contentDescription = null,
                tint = LuxeGold,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = rating.toString(),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
        )
    }
}

// ==========================================
// 8. QUANTITY SELECTOR
// ==========================================

@Composable
fun QuantitySelector(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "quantity_selector"
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .border(1.dp, LuxeLightGray, RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        IconButton(
            onClick = { if (quantity > 1) onQuantityChange(quantity - 1) },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease quantity",
                tint = LuxeBlack,
                modifier = Modifier.size(16.dp)
            )
        }
        
        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.testTag("quantity_value")
        )
        
        IconButton(
            onClick = { onQuantityChange(quantity + 1) },
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase quantity",
                tint = LuxeBlack,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ==========================================
// 9. CHIPS
// ==========================================

@Composable
fun LuxeChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) LuxeBlack else LuxeLightGray)
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (isSelected) LuxeWhite else LuxeBlack,
                letterSpacing = 1.sp
            )
        )
    }
}

// ==========================================
// 10. LOADING & SKELETON
// ==========================================

@Composable
fun SkeletonLoading(
    modifier: Modifier = Modifier,
    width: Dp = Dp.Unspecified,
    height: Dp = Dp.Unspecified,
    shape: RoundedCornerShape = RoundedCornerShape(8.dp)
) {
    val transition = rememberInfiniteTransition(label = "")
    val alpha by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )
    
    Box(
        modifier = modifier
            .then(if (width != Dp.Unspecified) Modifier.width(width) else Modifier)
            .then(if (height != Dp.Unspecified) Modifier.height(height) else Modifier)
            .clip(shape)
            .background(LuxeMediumGray.copy(alpha = alpha))
    )
}

@Composable
fun LuxeLoadingIndicator(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = LuxeGold,
            strokeWidth = 3.dp,
            modifier = Modifier.size(48.dp)
        )
    }
}

// ==========================================
// 11. STATES (EMPTY, ERROR, OFFLINE)
// ==========================================

@Composable
fun EmptyState(
    title: String,
    message: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.SentimentDissatisfied,
    testTag: String = "empty_state"
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(LuxeGold.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = LuxeGold,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray),
            textAlign = TextAlign.Center
        )
        if (actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(32.dp))
            LuxeButton(
                text = actionText,
                onClick = onActionClick,
                modifier = Modifier.widthIn(min = 200.dp)
            )
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Error indicator",
            tint = LuxeError,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "SOMETHING WENT AMISS",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        LuxeButton(
            text = "Retry Transaction",
            onClick = onRetry
        )
    }
}

@Composable
fun OfflineScreen(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuxeBackgroundDark)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CloudOff,
            contentDescription = "Offline indicator",
            tint = LuxeGold,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "LOST CONNECTION",
            style = MaterialTheme.typography.headlineSmall.copy(
                color = LuxeWhite,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "The Aura Private Server could not be reached. Please check your secure network details.",
            style = MaterialTheme.typography.bodyMedium.copy(color = LuxeLightGray.copy(alpha = 0.7f)),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = LuxeGold, contentColor = LuxeBlack),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text(
                text = "RECONNECT SECURELY",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
        }
    }
}

// ==========================================
// 12. FILTER & SORT PANELS (BOTTOM SHEETS)
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterPanel(
    selectedCategory: String?,
    onCategorySelect: (String?) -> Unit,
    priceRange: ClosedFloatingPointRange<Double>,
    onPriceRangeChange: (ClosedFloatingPointRange<Double>) -> Unit,
    onDismissRequest: () -> Unit,
    onApply: () -> Unit,
    categoriesList: List<String>
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = LuxeWhite,
        contentColor = LuxeBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = "FILTER SELECTIONS",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            // Category list
            Text(
                text = "CATEGORY",
                style = MaterialTheme.typography.labelMedium.copy(color = LuxeMediumGray, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LuxeChip(
                    text = "ALL",
                    isSelected = selectedCategory == null,
                    onClick = { onCategorySelect(null) }
                )
                categoriesList.forEach { cat ->
                    LuxeChip(
                        text = cat,
                        isSelected = selectedCategory?.equals(cat, ignoreCase = true) == true,
                        onClick = { onCategorySelect(cat) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            
            // Price range slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "PRICE RANGE",
                    style = MaterialTheme.typography.labelMedium.copy(color = LuxeMediumGray, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                )
                Text(
                    text = "$${priceRange.start.toInt()} - $${priceRange.endInclusive.toInt()}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = LuxeGold)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            RangeSlider(
                value = priceRange.start.toFloat()..priceRange.endInclusive.toFloat(),
                onValueChange = { onPriceRangeChange(it.start.toDouble()..it.endInclusive.toDouble()) },
                valueRange = 0f..20000f,
                colors = SliderDefaults.colors(
                    activeTrackColor = LuxeGold,
                    inactiveTrackColor = LuxeLightGray,
                    thumbColor = LuxeBlack
                )
            )
            Spacer(modifier = Modifier.height(40.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LuxeOutlinedButton(
                    text = "Reset All",
                    onClick = {
                        onCategorySelect(null)
                        onPriceRangeChange(0.0..20000.0)
                    },
                    modifier = Modifier.weight(1f)
                )
                LuxeButton(
                    text = "Apply Filters",
                    onClick = {
                        onApply()
                        onDismissRequest()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortPanel(
    selectedSort: com.example.presentation.SortOption,
    onSortSelect: (com.example.presentation.SortOption) -> Unit,
    onDismissRequest: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = LuxeWhite,
        contentColor = LuxeBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = "SORT BY",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            val sortOptions = listOf(
                com.example.presentation.SortOption.DEFAULT to "Default Curator Selection",
                com.example.presentation.SortOption.PRICE_LOW_HIGH to "Price: Low to High",
                com.example.presentation.SortOption.PRICE_HIGH_LOW to "Price: High to Low",
                com.example.presentation.SortOption.RATING to "Highest Rating"
            )
            
            sortOptions.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSortSelect(option.first)
                            onDismissRequest()
                        }
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option.second,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (selectedSort == option.first) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedSort == option.first) LuxeGold else LuxeBlack
                        )
                    )
                    if (selectedSort == option.first) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Active selection", tint = LuxeGold)
                    }
                }
                Divider(color = LuxeLightGray)
            }
        }
    }
}
