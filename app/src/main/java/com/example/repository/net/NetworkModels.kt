package com.example.repository.net

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SupabaseSignUpRequest(
    val email: String,
    val password: String,
    val data: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class SupabaseSignInRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthResponse(
    val access_token: String?,
    val token_type: String?,
    val expires_in: Long?,
    val user: SupabaseUser?
)

@JsonClass(generateAdapter = true)
data class SupabaseUser(
    val id: String,
    val email: String?,
    val user_metadata: Map<String, String>?
)

@JsonClass(generateAdapter = true)
data class StripePaymentIntentRequest(
    val amount: Long, // in cents
    val currency: String = "usd",
    val payment_method_types: List<String> = listOf("card")
)

@JsonClass(generateAdapter = true)
data class StripePaymentIntentResponse(
    val id: String,
    val client_secret: String,
    val status: String
)

@JsonClass(generateAdapter = true)
data class SupabaseProduct(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val old_price: Double? = null,
    val rating: Double,
    val review_count: Int,
    val image_url: String,
    val description: String,
    val details: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val sizes: List<String> = emptyList(),
    val is_new: Boolean = false,
    val is_trending: Boolean = false,
    val in_stock: Boolean = true,
    val stock_count: Int = 10
)

@JsonClass(generateAdapter = true)
data class SupabaseCategory(
    val id: String,
    val name: String,
    val image_url: String,
    val item_count: Int
)

@JsonClass(generateAdapter = true)
data class SupabaseOrder(
    val id: String,
    val user_id: String,
    val date: String,
    val total_amount: Double,
    val status: String,
    val shipping_address: String,
    val tracking_number: String? = null,
    val items_json: String // JSON representation of CartItem list
)

@JsonClass(generateAdapter = true)
data class SupabaseReview(
    val id: String,
    val product_id: String,
    val user_name: String,
    val rating: Int,
    val comment: String,
    val date: String,
    val verified_purchase: Boolean = true,
    val user_avatar: String? = null
)
