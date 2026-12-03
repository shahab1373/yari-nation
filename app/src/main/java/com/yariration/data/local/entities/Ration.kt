package com.yariration.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * موجودیت جیره
 * شامل اطلاعات کلی یک جیره محاسبه‌شده
 */
@Entity(tableName = "rations")
data class Ration(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val animalInfoId: Long, // ارجاع به AnimalInfo
    val name: String, // نام جیره
    val rationType: String, // analyze_existing یا automatic_formulation
    
    // اطلاعات محاسبه‌شده
    val totalDryMatter: Double = 0.0,
    val totalCrudeProtein: Double = 0.0,
    val totalMetabolizableEnergy: Double = 0.0,
    val totalNetEnergy: Double = 0.0,
    val totalCrudeFat: Double = 0.0,
    val totalCrudeFiber: Double = 0.0,
    val totalNdf: Double = 0.0,
    val totalAdf: Double = 0.0,
    val totalCalcium: Double = 0.0,
    val totalPhosphorus: Double = 0.0,
    val totalMagnesium: Double = 0.0,
    val totalSodium: Double = 0.0,
    val totalPotassium: Double = 0.0,
    val totalLysine: Double = 0.0,
    val totalMethionine: Double = 0.0,
    
    // هزینه
    val totalCostPerKg: Double = 0.0, // قیمت هر کیلو (تومان)
    val totalCostPerTon: Double = 0.0, // قیمت هر تن (تومان)
    val dailyFeedCost: Double = 0.0, // هزینه روزانه (تومان)
    val monthlyFeedCost: Double = 0.0, // هزینه ماهانه (تومان)
    
    // وضعیت
    val isValid: Boolean = true, // آیا جیره معتبر است؟
    val validationErrors: String = "", // خطاهای اعتبارسنجی
    val warnings: String = "", // هشدارها
    
    // یادداشت‌ها
    val notes: String = "",
    
    // تاریخ ایجاد
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
