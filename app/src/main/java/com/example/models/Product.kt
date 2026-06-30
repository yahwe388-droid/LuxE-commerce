package com.example.models

import java.util.UUID

data class Review(
    val id: String = UUID.randomUUID().toString(),
    val userName: String,
    val userAvatar: String? = null,
    val rating: Int,
    val date: String,
    val comment: String,
    val verifiedPurchase: Boolean = true
)

data class Product(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val oldPrice: Double? = null,
    val rating: Double,
    val reviewCount: Int,
    val imageUrl: String,
    val description: String,
    val details: List<String>,
    val colors: List<String> = listOf("#0F0F0F", "#D4AF37", "#FFFFFF"),
    val sizes: List<String> = listOf("S", "M", "L", "XL"),
    val reviews: List<Review> = emptyList(),
    val isNew: Boolean = false,
    val isTrending: Boolean = false,
    val inStock: Boolean = true,
    val stockCount: Int = 10
)

data class CartItem(
    val product: Product,
    val quantity: Int = 1,
    val selectedColor: String = "#0F0F0F",
    val selectedSize: String = "M"
)

data class Order(
    val id: String,
    val date: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val status: OrderStatus,
    val shippingAddress: String,
    val trackingNumber: String? = null
)

enum class OrderStatus {
    PROCESSING, SHIPPED, DELIVERED, CANCELLED
}

data class Category(
    val id: String,
    val name: String,
    val imageUrl: String,
    val itemCount: Int
)

data class FAQItem(
    val question: String,
    val answer: String,
    var isExpanded: Boolean = false
)

data class NotificationItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val date: String,
    val isRead: Boolean = false,
    val type: NotificationType = NotificationType.PROMO
)

enum class NotificationType {
    ORDER, PROMO, SYSTEM
}
