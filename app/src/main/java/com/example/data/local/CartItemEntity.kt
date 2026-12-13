package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val productName: String,
    val planId: String,
    val planLabel: String,
    val priceDzd: Int,
    val priceUsd: Double,
    val quantity: Int = 1,
    val addedAtMillis: Long = System.currentTimeMillis()
)
