package com.yariration.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * موجودیت اجزای جیره
 * شامل مواد اولیه‌ای که در یک جیره استفاده شده‌اند
 */
@Entity(tableName = "ration_ingredients")
data class RationIngredient(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val rationId: Long, // ارجاع به Ration
    val ingredientId: Long, // ارجاع به Ingredient
    
    // مقدار مصرف
    val amountKg: Double, // مقدار به کیلوگرم (در 100 کیلو جیره)
    val percentage: Double, // درصد در جیره
    
    // قیمت در زمان استفاده
    val pricePerKgAtTime: Double, // قیمت در زمان ایجاد جیره
    val costShare: Double, // هزینه سهم این ماده در جیره
    
    // ترتیب نمایش
    val displayOrder: Int = 0
)
