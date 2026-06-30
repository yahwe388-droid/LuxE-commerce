package com.example.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.*
import com.example.models.Category
import com.example.models.Product
import com.example.presentation.LuxeViewModel
import com.example.presentation.SortOption
import com.example.ui.theme.*

// ==========================================
// 1. HOME SCREEN
// ==========================================

@Composable
fun HomeScreen(
    viewModel: LuxeViewModel,
    onProductClick: (Product) -> Unit,
    onCategoryClick: (Category) -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val products by viewModel.filteredProducts.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    
    val banners = listOf(
        "https://images.unsplash.com/photo-1524592094714-0f0654e20314?auto=format&fit=crop&q=80&w=800" to "THE ART OF TIME: FINE HOROLOGY",
        "https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&q=80&w=800" to "PARIS couture: PURE SILK INTRIGUE",
        "https://images.unsplash.com/photo-1590874103328-eac38a683ce7?auto=format&fit=crop&q=80&w=800" to "BESPOKE TEXTURES: LUXURY BAGS"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_column"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Hero image carousel
        item {
            Box(modifier = Modifier.padding(16.dp)) {
                ImageCarousel(
                    banners = banners,
                    onBannerClick = { /* Clicked Banner */ }
                )
            }
        }

        // Quick Category Shortcuts Row
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "THE PRIVATE COLLECTION",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(com.example.repository.LuxeRepository.categories, key = { it.id }) { cat ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(LuxeBlack)
                                .clickable { onCategoryClick(cat) }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = cat.name.uppercase(),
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
        }

        // Trending Items row
        item {
            Column(modifier = Modifier.padding(vertical = 16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TRENDING PIECES",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = "VIEW ALL",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = LuxeGold,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .clickable { onViewAllClick() }
                            .testTag("home_view_all_trending")
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val trending = products.filter { it.isTrending }
                    items(trending, key = { it.id }) { item ->
                        ProductCard(
                            product = item,
                            onProductClick = { onProductClick(item) },
                            onWishlistToggle = { viewModel.toggleWishlist(item.id) },
                            isWishlisted = wishlistIds.contains(item.id),
                            modifier = Modifier.width(180.dp),
                            testTag = "trending_product"
                        )
                    }
                }
            }
        }

        // Beautiful curated vertical grid of arrivals
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = "NEW CURATIONS",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        val nonTrending = products.filter { !it.isTrending || it.isNew }
        items(nonTrending.chunked(2)) { pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ProductCard(
                    product = pair[0],
                    onProductClick = { onProductClick(pair[0]) },
                    onWishlistToggle = { viewModel.toggleWishlist(pair[0].id) },
                    isWishlisted = wishlistIds.contains(pair[0].id),
                    modifier = Modifier.weight(1f),
                    testTag = "curated_product"
                )
                if (pair.size > 1) {
                    ProductCard(
                        product = pair[1],
                        onProductClick = { onProductClick(pair[1]) },
                        onWishlistToggle = { viewModel.toggleWishlist(pair[1].id) },
                        isWishlisted = wishlistIds.contains(pair[1].id),
                        modifier = Modifier.weight(1f),
                        testTag = "curated_product"
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// ==========================================
// 2. CATEGORIES SCREEN
// ==========================================

@Composable
fun CategoriesScreen(
    viewModel: LuxeViewModel,
    onCategoryClick: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("categories_screen_list"),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "SALONS BY SPECIALTY",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Light,
                    letterSpacing = 1.5.sp
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        items(com.example.repository.LuxeRepository.categories) { cat ->
            CategoryCard(
                category = cat,
                onCategoryClick = onCategoryClick
            )
        }
    }
}

// ==========================================
// 3. PRODUCTS (CATALOG) SCREEN WITH FILTERS
// ==========================================

@Composable
fun ProductsCatalogScreen(
    viewModel: LuxeViewModel,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val products by viewModel.filteredProducts.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val priceRange by viewModel.priceRange.collectAsState()
    val sortBy by viewModel.sortBy.collectAsState()
    
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }
    
    // Internal variables for sheets to allow smooth state hoisting
    var draftCategory by remember(selectedCategory) { mutableStateOf(selectedCategory) }
    var draftPriceRange by remember(priceRange) { mutableStateOf(priceRange) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("catalog_screen_layout")
    ) {
        // Quick Action Controls Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (selectedCategory != null) selectedCategory!!.uppercase() else "ALL PRIVATE PIECES",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                )
                Text(
                    text = "${products.size} Items Curated",
                    style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray)
                )
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Filter Button Accent
                Button(
                    onClick = { showFilterSheet = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedCategory != null || priceRange.start > 0 || priceRange.endInclusive < 20000) LuxeGold else LuxeBlack,
                        contentColor = if (selectedCategory != null || priceRange.start > 0 || priceRange.endInclusive < 20000) LuxeBlack else LuxeWhite
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("filter_pane_toggle")
                ) {
                    Icon(imageVector = Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("FILTER", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
                
                // Sort Button
                Button(
                    onClick = { showSortSheet = true },
                    colors = ButtonDefaults.buttonColors(containerColor = LuxeLightGray, contentColor = LuxeBlack),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("sort_pane_toggle")
                ) {
                    Icon(imageVector = Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SORT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
        
        if (products.isEmpty()) {
            EmptyState(
                title = "No Masterpieces Found",
                message = "Refine your filters or prices to discover other elite curated items.",
                actionText = "Clear All Filters",
                onActionClick = { viewModel.resetFilters() }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.testTag("catalog_grid")
            ) {
                items(products) { item ->
                    ProductCard(
                        product = item,
                        onProductClick = { onProductClick(item) },
                        onWishlistToggle = { viewModel.toggleWishlist(item.id) },
                        isWishlisted = wishlistIds.contains(item.id),
                        testTag = "catalog_item"
                    )
                }
            }
        }
    }
    
    // Bottom Sheets
    if (showFilterSheet) {
        FilterPanel(
            selectedCategory = draftCategory,
            onCategorySelect = { draftCategory = it },
            priceRange = draftPriceRange,
            onPriceRangeChange = { draftPriceRange = it },
            onDismissRequest = { showFilterSheet = false },
            onApply = {
                viewModel.selectCategory(draftCategory)
                viewModel.updatePriceFilter(draftPriceRange.start, draftPriceRange.endInclusive)
            },
            categoriesList = com.example.repository.LuxeRepository.categories.map { it.name }
        )
    }
    
    if (showSortSheet) {
        SortPanel(
            selectedSort = sortBy,
            onSortSelect = { viewModel.updateSortOrder(it) },
            onDismissRequest = { showSortSheet = false }
        )
    }
}

// ==========================================
// 4. SEARCH SCREEN
// ==========================================

@Composable
fun SearchScreen(
    viewModel: LuxeViewModel,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val query by viewModel.searchQuery.collectAsState()
    val products by viewModel.filteredProducts.collectAsState()
    val wishlistIds by viewModel.wishlistIds.collectAsState()

    val suggestions = listOf("Chronograph", "Silk Gown", "Oud", "Tote", "Diamond")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("search_screen_layout")
    ) {
        LuxeSearchBar(
            query = query,
            onQueryChange = { viewModel.updateSearchQuery(it) },
            onFilterClick = { /* Handled elsewhere or open direct filter */ },
            testTag = "search_screen_query_input"
        )
        
        if (query.isBlank()) {
            // Elegant suggestion chips
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "SUGGESTED DISCOVERIES",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = LuxeMediumGray,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { sug ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(LuxeLightGray)
                            .clickable { viewModel.updateSearchQuery(sug) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("suggestion_chip_$sug")
                    ) {
                        Text(
                            text = sug.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = LuxeBlack,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
            // Beautiful descriptive prompt
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = LuxeGold.copy(alpha = 0.5f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "DISCOVER AURA CREATIONS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = LuxeMediumGray,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = "Enter any key term to scan our secure global vaults.",
                        style = MaterialTheme.typography.bodySmall.copy(color = LuxeMediumGray),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Search Results Grid
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "DISCOVERED TREASURES (${products.size})",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = LuxeMediumGray,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            if (products.isEmpty()) {
                EmptyState(
                    title = "The Search Yielded No Items",
                    message = "No pieces matched '$query'. Verify your search credentials.",
                    icon = Icons.Default.SearchOff
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 100.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.testTag("search_results_grid")
                ) {
                    items(products) { item ->
                        ProductCard(
                            product = item,
                            onProductClick = { onProductClick(item) },
                            onWishlistToggle = { viewModel.toggleWishlist(item.id) },
                            isWishlisted = wishlistIds.contains(item.id),
                            testTag = "search_item"
                        )
                    }
                }
            }
        }
    }
}

// FlowRow implementation for compact screens
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    // Basic FlowRow emulation using a centered Column/Row or simple Compose layout.
    // In actual Compose we can stack them, or for mock purposes:
    Box(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = horizontalArrangement,
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}

// ==========================================
// 5. WISHLIST SCREEN
// ==========================================

@Composable
fun WishlistScreen(
    viewModel: LuxeViewModel,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val wishlistIds by viewModel.wishlistIds.collectAsState()
    val allProducts = com.example.repository.LuxeRepository.products
    val wishlistProducts = allProducts.filter { wishlistIds.contains(it.id) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("wishlist_screen_layout")
    ) {
        Text(
            text = "YOUR LOOKBOOK",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Light,
                letterSpacing = 2.sp
            ),
            modifier = Modifier.padding(vertical = 16.dp)
        )
        
        if (wishlistProducts.isEmpty()) {
            EmptyState(
                title = "Lookbook is Vacant",
                message = "Heart items as you explore the Private Salon to catalog your private collection.",
                icon = Icons.Default.FavoriteBorder,
                testTag = "wishlist_empty_state"
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.testTag("wishlist_grid")
            ) {
                items(wishlistProducts) { item ->
                    ProductCard(
                        product = item,
                        onProductClick = { onProductClick(item) },
                        onWishlistToggle = { viewModel.toggleWishlist(item.id) },
                        isWishlisted = true,
                        testTag = "wishlist_item"
                    )
                }
            }
        }
    }
}
