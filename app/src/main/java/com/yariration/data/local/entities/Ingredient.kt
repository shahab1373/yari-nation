package com.yariration.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * موجودیت مواد اولیه
 * شامل تمام اطلاعات تغذیه‌ای و قیمت یک ماده اولیه
 */
@Entity(tableName = "ingredients")
data class Ingredient(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // اطلاعات پایه
    val name: String,
    val nameEn: String = "",
    val category: String, // غلات، سبوس، پروتئین، معدنی، افزودنی
    val isActive: Boolean = true,
    
    // اطلاعات تغذیه‌ای (به ازای 100 گرم یا درصد)
    val dryMatter: Double = 0.0, // ماده خشک (%)
    val crudeProtein: Double = 0.0, // پروتئین خام (%)
    val metabolizableEnergy: Double = 0.0, // انرژی قابل متابولیسم (kcal/kg)
    val netEnergy: Double = 0.0, // انرژی خالص (Mcal/kg)
    val crudeFat: Double = 0.0, // چربی خام (%)
    val crudeFiber: Double = 0.0, // فیبر خام (%)
    val ndf: Double = 0.0, // NDF (%)
    val adf: Double = 0.0, // ADF (%)
    val ash: Double = 0.0, // خاکستر (%)
    
    // مواد معدنی (%)
    val calcium: Double = 0.0, // کلسیم
    val phosphorus: Double = 0.0, // فسفر
    val magnesium: Double = 0.0, // منیزیم
    val sodium: Double = 0.0, // سدیم
    val potassium: Double = 0.0, // پتاسیم
    val chlorine: Double = 0.0, // کلر
    val sulfur: Double = 0.0, // گوگرد
    
    // اسیدهای آمینه (%)
    val lysine: Double = 0.0, // لیزین
    val methionine: Double = 0.0, // متیونین
    val cystine: Double = 0.0, // سیستین
    val threonine: Double = 0.0, // ترئونین
    val tryptophan: Double = 0.0, // تریپتوفان
    val arginine: Double = 0.0, // آرژینین
    
    // ویتامین‌ها (IU/kg یا mg/kg)
    val vitaminA: Double = 0.0,
    val vitaminD: Double = 0.0,
    val vitaminE: Double = 0.0,
    
    // اطلاعات قیمت
    val pricePerKg: Double = 0.0, // قیمت به تومان
    val lastPriceUpdate: Long = System.currentTimeMillis(),
    
    // اطلاعات آنالیز
    val analysisSource: String = "", // منبع آنالیز
    val analysisDate: Long? = null, // تاریخ آنالیز
    val isLabAnalysis: Boolean = false, // آیا از آزمایشگاه است؟
    val basisType: String = "DM", // DM (ماده خشک) یا AF (As-Fed)
    
    // محدودیت‌های مصرف
    val minPercent: Double = 0.0, // حداقل درصد در جیره
    val maxPercent: Double = 100.0, // حداکثر درصد در جیره
    val suitableForCattle: Boolean = true,
    val suitableForSheep: Boolean = true,
    val suitableForGoat: Boolean = true,
    val suitableForHorse: Boolean = true,
    val suitableForRabbit: Boolean = true,
    val suitableForPoultry: Boolean = true,
    
    // هشدارهای ایمنی
    val safetyWarnings: String = "",
    val notes: String = "",
    
    // تاریخ ایجاد و ویرایش
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
