package com.example.repository.net

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

// ==========================================
// SUPABASE CLIENTS & INTERFACES
// ==========================================

interface SupabaseAuthService {
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Body request: SupabaseSignUpRequest
    ): Response<SupabaseAuthResponse>

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(
        @Body request: SupabaseSignInRequest
    ): Response<SupabaseAuthResponse>

    @POST("auth/v1/recover")
    suspend fun recoverPassword(
        @Body body: Map<String, String>
    ): Response<ResponseBody>
}

interface SupabaseDatabaseService {
    @GET("rest/v1/products")
    suspend fun getProducts(
        @Header("Range") range: String = "0-99"
    ): Response<List<SupabaseProduct>>

    @POST("rest/v1/products")
    suspend fun createProduct(
        @Body product: SupabaseProduct
    ): Response<List<SupabaseProduct>>

    @GET("rest/v1/categories")
    suspend fun getCategories(): Response<List<SupabaseCategory>>

    @GET("rest/v1/orders")
    suspend fun getOrders(
        @Query("user_id") userId: String
    ): Response<List<SupabaseOrder>>

    @POST("rest/v1/orders")
    @Headers("Prefer: return=representation")
    suspend fun createOrder(
        @Body order: SupabaseOrder
    ): Response<List<SupabaseOrder>>

    @GET("rest/v1/reviews")
    suspend fun getReviews(
        @Query("product_id") productId: String
    ): Response<List<SupabaseReview>>

    @POST("rest/v1/reviews")
    @Headers("Prefer: return=representation")
    suspend fun createReview(
        @Body review: SupabaseReview
    ): Response<List<SupabaseReview>>
}

interface StripePaymentService {
    @FormUrlEncoded
    @POST("v1/payment_intents")
    suspend fun createPaymentIntent(
        @Header("Authorization") apiKey: String,
        @Field("amount") amount: Long,
        @Field("currency") currency: String = "usd",
        @Field("payment_method_types[]") paymentMethod: String = "card"
    ): Response<StripePaymentIntentResponse>
}

object RetrofitClients {
    private val TAG = "RetrofitClients"

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    // Retrieve values safely from BuildConfig
    val supabaseUrl: String by lazy {
        val url = BuildConfig.SUPABASE_URL
        if (url.startsWith("http")) url else "https://placeholder-project.supabase.co/"
    }

    val supabaseAnonKey: String by lazy {
        BuildConfig.SUPABASE_ANON_KEY
    }

    val stripeSecretKey: String by lazy {
        BuildConfig.STRIPE_SECRET_KEY
    }

    private fun getOkHttpClient(token: String? = null): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(Interceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .header("apikey", supabaseAnonKey)
                    .header("Authorization", "Bearer ${token ?: supabaseAnonKey}")
                val request = requestBuilder.build()
                chain.proceed(request)
            })
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    fun getAuthService(): SupabaseAuthService? {
        return try {
            Retrofit.Builder()
                .baseUrl(supabaseUrl)
                .client(getOkHttpClient())
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(SupabaseAuthService::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating SupabaseAuthService", e)
            null
        }
    }

    fun getDatabaseService(userToken: String? = null): SupabaseDatabaseService? {
        return try {
            Retrofit.Builder()
                .baseUrl(supabaseUrl)
                .client(getOkHttpClient(userToken))
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(SupabaseDatabaseService::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating SupabaseDatabaseService", e)
            null
        }
    }

    fun getStripeService(): StripePaymentService? {
        return try {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            Retrofit.Builder()
                .baseUrl("https://api.stripe.com/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(StripePaymentService::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating StripePaymentService", e)
            null
        }
    }
}
