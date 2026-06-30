package com.example.repository

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.repository.db.AppDatabase
import com.example.repository.db.CategoryEntity
import com.example.repository.db.ProductEntity
import com.example.repository.net.RetrofitClients

class SyncDatabaseWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("SyncDatabaseWorker", "Starting background sync of products and categories...")
        return try {
            val db = AppDatabase.getDatabase(applicationContext)
            val dbService = RetrofitClients.getDatabaseService()

            if (dbService == null) {
                Log.d("SyncDatabaseWorker", "Supabase DB Service unavailable. Background sync skipped.")
                return Result.success()
            }

            val productsResponse = dbService.getProducts()
            if (productsResponse.isSuccessful) {
                productsResponse.body()?.let { netProducts ->
                    val entities = netProducts.map { net ->
                        ProductEntity(
                            id = net.id,
                            name = net.name,
                            category = net.category,
                            price = net.price,
                            oldPrice = net.old_price,
                            rating = net.rating,
                            reviewCount = net.review_count,
                            imageUrl = net.image_url,
                            description = net.description,
                            details = net.details,
                            colors = net.colors,
                            sizes = net.sizes,
                            isNew = net.is_new,
                            isTrending = net.is_trending,
                            inStock = net.in_stock,
                            stockCount = net.stock_count
                        )
                    }
                    db.productDao().clearProducts()
                    db.productDao().insertProducts(entities)
                    Log.d("SyncDatabaseWorker", "Successfully synced ${entities.size} products from remote.")
                }
            }

            val categoriesResponse = dbService.getCategories()
            if (categoriesResponse.isSuccessful) {
                categoriesResponse.body()?.let { netCategories ->
                    val entities = netCategories.map { net ->
                        CategoryEntity(
                            id = net.id,
                            name = net.name,
                            imageUrl = net.image_url,
                            itemCount = net.item_count
                        )
                    }
                    db.categoryDao().clearCategories()
                    db.categoryDao().insertCategories(entities)
                    Log.d("SyncDatabaseWorker", "Successfully synced ${entities.size} categories from remote.")
                }
            }

            Result.success()
        } catch (e: Exception) {
            Log.e("SyncDatabaseWorker", "Failed to sync background database due to error", e)
            Result.retry()
        }
    }
}
