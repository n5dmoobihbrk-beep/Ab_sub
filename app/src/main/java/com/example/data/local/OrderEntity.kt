package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderCode: String,
    val itemsSummary: String,
    val totalDzd: Int,
    val totalUsd: Double,
    val currencyCode: String,
    val customerName: String,
    val activationEmail: String,
    val whatsappNumber: String,
    val paymentMethod: String,
    val promoCode: String?,
    val status: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
