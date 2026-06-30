package com.example.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.*
import com.example.repository.LuxeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortOption {
    DEFAULT, PRICE_LOW_HIGH, PRICE_HIGH_LOW, RATING
}

class LuxeViewModel : ViewModel() {

    // --- Core Repositories State Streams ---
    val cartItems: StateFlow<List<CartItem>> = LuxeRepository.cartItems
    val wishlistIds: StateFlow<Set<String>> = LuxeRepository.wishlistIds
    val orders: StateFlow<List<Order>> = LuxeRepository.orders
    val notifications: StateFlow<List<NotificationItem>> = LuxeRepository.notifications

    // --- Profile State Streams ---
    val userProfileName: StateFlow<String> = LuxeRepository.userProfileName
    val userProfileEmail: StateFlow<String> = LuxeRepository.userProfileEmail
    val userProfileAddress: StateFlow<String> = LuxeRepository.userProfileAddress
    val userProfilePhone: StateFlow<String> = LuxeRepository.userProfilePhone
    val userProfileTier: StateFlow<String> = LuxeRepository.userProfileTier

    // --- UI Local Filters & Queries Streams ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _priceRange = MutableStateFlow(0.0..20000.0)
    val priceRange = _priceRange.asStateFlow()

    private val _sortBy = MutableStateFlow(SortOption.DEFAULT)
    val sortBy = _sortBy.asStateFlow()

    private val _selectedProduct = MutableStateFlow<Product?>(LuxeRepository.products.first())
    val selectedProduct = _selectedProduct.asStateFlow()

    // --- Derived State Flows (Reactive Searching, Filtering, and Sorting) ---
    val filteredProducts: StateFlow<List<Product>> = combine(
        MutableStateFlow(LuxeRepository.products),
        _searchQuery,
        _selectedCategory,
        _priceRange,
        _sortBy
    ) { rawProducts, query, category, priceLimit, sort ->
        var list = rawProducts

        // Apply Search Query
        if (query.isNotBlank()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
            }
        }

        // Apply Category Filter
        if (category != null) {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }

        // Apply Price Range
        list = list.filter { it.price in priceLimit }

        // Apply Sorting
        when (sort) {
            SortOption.DEFAULT -> list
            SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.price }
            SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.price }
            SortOption.RATING -> list.sortedByDescending { it.rating }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, LuxeRepository.products)

    // --- State Toggles ---
    private val _isOffline = MutableStateFlow(false)
    val isOffline = _isOffline.asStateFlow()

    private val _hasError = MutableStateFlow(false)
    val hasError = _hasError.asStateFlow()

    // --- Authentication & Stripe States ---
    val isLoggedIn: StateFlow<Boolean> = LuxeRepository.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _authError = MutableStateFlow<String?>(null)
    val authError = _authError.asStateFlow()

    private val _isProcessingPayment = MutableStateFlow(false)
    val isProcessingPayment = _isProcessingPayment.asStateFlow()

    // --- Authentication Actions (Supabase Auth) ---
    fun registerConnoisseur(email: String, name: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val success = LuxeRepository.signUp(email, password, name)
            if (success) {
                onSuccess()
            } else {
                _authError.value = "Registration request declined by private vault."
            }
        }
    }

    fun authenticateConnoisseur(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val success = LuxeRepository.signIn(email, password)
            if (success) {
                onSuccess()
            } else {
                _authError.value = "Access code verification failed."
            }
        }
    }

    fun recoverAccessCode(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            LuxeRepository.resetPassword(email)
            onSuccess()
        }
    }

    fun terminateSession(onSuccess: () -> Unit) {
        viewModelScope.launch {
            LuxeRepository.signOut()
            onSuccess()
        }
    }

    // --- Cart & Wishlist Actions ---
    fun toggleWishlist(productId: String) {
        LuxeRepository.toggleWishlist(productId)
    }

    fun addToCart(product: Product, quantity: Int, color: String, size: String) {
        LuxeRepository.addToCart(product, quantity, color, size)
    }

    fun removeFromCart(item: CartItem) {
        LuxeRepository.removeFromCart(item)
    }

    fun updateCartItemQuantity(item: CartItem, quantity: Int) {
        LuxeRepository.updateCartItemQuantity(item, quantity)
    }

    fun clearCart() {
        LuxeRepository.clearCart()
    }

    // --- Stripe Payments Integration ---
    fun checkoutWithStripe(address: String, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            _isProcessingPayment.value = true
            val total = cartItems.value.sumOf { it.product.price * it.quantity }
            
            // 1. Process secure payment intent via Stripe SDK
            val paymentApproved = LuxeRepository.processStripePayment(total)
            
            if (paymentApproved) {
                // 2. If Stripe approves, place database order in Supabase
                val order = LuxeRepository.placeOrder(address)
                _isProcessingPayment.value = false
                onSuccess(order.id)
            } else {
                _isProcessingPayment.value = false
                onFailure("Payment authorization declined by merchant bank.")
            }
        }
    }

    fun checkout(address: String): Order {
        return LuxeRepository.placeOrder(address)
    }

    // --- Search & Filter Mutators ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryName: String?) {
        _selectedCategory.value = categoryName
    }

    fun updatePriceFilter(min: Double, max: Double) {
        _priceRange.value = min..max
    }

    fun updateSortOrder(option: SortOption) {
        _sortBy.value = option
    }

    fun selectProduct(product: Product) {
        _selectedProduct.value = product
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _priceRange.value = 0.0..20000.0
        _sortBy.value = SortOption.DEFAULT
    }

    // --- Profile Update Actions ---
    fun saveProfile(name: String, email: String, address: String, phone: String) {
        LuxeRepository.updateProfile(name, email, address, phone)
    }

    // --- Notifications actions ---
    fun markNotificationAsRead(id: String) {
        LuxeRepository.markNotificationAsRead(id)
    }

    fun clearNotifications() {
        LuxeRepository.clearNotifications()
    }

    // --- State Simulators for UI Flows ---
    fun simulateNetworkOffline(offline: Boolean) {
        _isOffline.value = offline
    }

    fun simulateErrorState(error: Boolean) {
        _hasError.value = error
    }
}
