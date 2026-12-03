package com.yariration.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * موجودیت اطلاعات حیوان
 * شامل مشخصات دام یا طیور برای جیره‌نویسی
 */
@Entity(tableName = "animal_info")
data class AnimalInfo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // نوع حیوان
    val animalType: String, // cattle, sheep, goat, horse, rabbit, chicken, turkey
    val breed: String, // نژاد
    val productionStage: String, // استارتر، پرواری، شیری، تخم‌گذار
    
    // اطلاعات عمومی
    val age: Int = 0, // سن به روز یا ماه
    val ageUnit: String = "month", // day, month, year
    val weight: Double = 0.0, // وزن زنده (کیلوگرم)
    val gender: String = "female", // male, female, mixed
    
    // اطلاعات تولیدی - گاو شیری
    val milkProduction: Double = 0.0, // تولید شیر روزانه (کیلوگرم)
    val milkFat: Double = 0.0, // درصد چربی شیر
    val milkProtein: Double = 0.0, // درصد پروتئین شیر
    val lactationDays: Int = 0, // روزهای شیردهی
    val parityNumber: Int = 0, // تعداد زایش
    
    // اطلاعات پرواری
    val targetWeight: Double = 0.0, // وزن هدف (کیلوگرم)
    val dailyGain: Double = 0.0, // افزایش وزن روزانه (کیلوگرم)
    val fatteningDuration: Int = 0, // مدت پرواربندی (روز)
    
    // وضعیت آبستنی
    val isPregnant: Boolean = false,
    val pregnancyDays: Int = 0,
    
    // اطلاعات طیور
    val eggProduction: Double = 0.0, // درصد تولید تخم
    val eggWeight: Double = 0.0, // وزن تخم (گرم)
    val numberOfBirds: Int = 0, // تعداد قطعه
    val dailyFeedIntake: Double = 0.0, // مصرف روزانه دان (گرم)
    
    // اطلاعات اسب
    val activityLevel: String = "maintenance", // maintenance, light, moderate, heavy
    val isBreeding: Boolean = false,
    
    // علوفه
    val forageType: String = "", // نوع علوفه
    val forageIntake: Double = 0.0, // مصرف علوفه (کیلوگرم)
    
    // یادداشت‌ها
    val farmName: String = "",
    val ownerName: String = "",
    val notes: String = "",
    
    // تاریخ ایجاد
    val createdAt: Long = System.currentTimeMillis()
)
