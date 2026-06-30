package com.example.repository.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.models.CartItem
import com.example.models.Review

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val oldPrice: Double?,
    val rating: Double,
    val reviewCount: Int,
    val imageUrl: String,
    val description: String,
    val details: List<String>,
    val colors: List<String>,
    val sizes: List<String>,
    val isNew: Boolean,
    val isTrending: Boolean,
    val inStock: Boolean,
    val stockCount: Int
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageUrl: String,
    val itemCount: Int
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val date: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val status: String,
    val shippingAddress: String,
    val trackingNumber: String?
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val date: String,
    val isRead: Boolean,
    val type: String
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val quantity: Int,
    val selectedColor: String,
    val selectedSize: String
)

@Entity(tableName = "wishlist")
data class WishlistItemEntity(
    @PrimaryKey val productId: String
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val userName: String,
    val userAvatar: String?,
    val rating: Int,
    val date: String,
    val comment: String,
    val verifiedPurchase: Boolean
)
