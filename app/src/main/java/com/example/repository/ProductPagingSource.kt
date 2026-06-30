package com.example.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.models.Product
import com.example.repository.db.ProductDao
import com.example.repository.db.ProductEntity
import com.example.repository.net.RetrofitClients

class ProductPagingSource(
    private val productDao: ProductDao
) : PagingSource<Int, Product>() {

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val page = params.key ?: 1
        val pageSize = params.loadSize

        return try {
            // First check local products cache
            var localProducts = LuxeRepository.products // fallback static list
            
            // In a production-grade app, we can retrieve paged list from database:
            // For simplicity, we filter/slice from our cached products flow or database
            val offset = (page - 1) * pageSize
            val allLocal = LuxeRepository.products
            
            val hasMore = offset + pageSize < allLocal.size
            val sliced = if (offset < allLocal.size) {
                allLocal.subList(offset, minOf(offset + pageSize, allLocal.size))
            } else {
                emptyList()
            }

            LoadResult.Page(
                data = sliced,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (hasMore) page + 1 else null
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}
