package com.yariration.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * موجودیت تاریخچه قیمت مواد اولیه
 */
@Entity(tableName = "price_history")
data class PriceHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val ingredientId: Long, // ارجاع به Ingredient
    val price: Double, // قیمت به تومان
    val date: Long = System.currentTimeMillis(),
    val source: String = "", // منبع قیمت
    val notes: String = ""
)
