package com.example.repository.db

import androidx.room.TypeConverter
import com.example.models.CartItem
import com.example.models.Review
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        val adapter = moshi.adapter<List<String>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        val adapter = moshi.adapter<List<String>>(type)
        return adapter.fromJson(value)
    }

    @TypeConverter
    fun fromCartItemList(value: List<CartItem>?): String? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, CartItem::class.java)
        val adapter = moshi.adapter<List<CartItem>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toCartItemList(value: String?): List<CartItem>? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, CartItem::class.java)
        val adapter = moshi.adapter<List<CartItem>>(type)
        return adapter.fromJson(value)
    }

    @TypeConverter
    fun fromReviewList(value: List<Review>?): String? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, Review::class.java)
        val adapter = moshi.adapter<List<Review>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toReviewList(value: String?): List<Review>? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, Review::class.java)
        val adapter = moshi.adapter<List<Review>>(type)
        return adapter.fromJson(value)
    }
}
