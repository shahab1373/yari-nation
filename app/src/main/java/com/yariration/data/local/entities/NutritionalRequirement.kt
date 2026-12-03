package com.yariration.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * موجودیت نیازهای تغذیه‌ای استاندارد
 * شامل استانداردهای تغذیه‌ای برای انواع دام و طیور
 */
@Entity(tableName = "nutritional_requirements")
data class NutritionalRequirement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // شناسایی
    val animalType: String, // cattle, sheep, goat, horse, rabbit, chicken, turkey
    val breed: String,
    val productionStage: String,
    
    // محدوده وزن و تولید
    val minWeight: Double = 0.0,
    val maxWeight: Double = 0.0,
    val minProduction: Double = 0.0, // شیر یا تخم
    val maxProduction: Double = 0.0,
    
    // نیازهای انرژی
    val meRequirement: Double = 0.0, // ME (kcal/day or kcal/kg)
    val neRequirement: Double = 0.0, // NE (Mcal/day)
    val minMeConcentration: Double = 0.0, // ME در جیره (kcal/kg)
    val maxMeConcentration: Double = 0.0,
    
    // نیازهای پروتئین
    val cpRequirement: Double = 0.0, // CP (g/day or %)
    val minCpPercent: Double = 0.0,
    val maxCpPercent: Double = 0.0,
    
    // فیبر
    val minCfPercent: Double = 0.0,
    val maxCfPercent: Double = 0.0,
    val minNdfPercent: Double = 0.0,
    val maxNdfPercent: Double = 0.0,
    val minAdfPercent: Double = 0.0,
    val maxAdfPercent: Double = 0.0,
    
    // مواد معدنی
    val calciumRequirement: Double = 0.0,
    val minCaPercent: Double = 0.0,
    val maxCaPercent: Double = 0.0,
    val phosphorusRequirement: Double = 0.0,
    val minPPercent: Double = 0.0,
    val maxPPercent: Double = 0.0,
    val caToP_MinRatio: Double = 1.0,
    val caToP_MaxRatio: Double = 2.0,
    
    val magnesiumRequirement: Double = 0.0,
    val sodiumRequirement: Double = 0.0,
    val potassiumRequirement: Double = 0.0,
    
    // اسیدهای آمینه
    val lysineRequirement: Double = 0.0,
    val methionineRequirement: Double = 0.0,
    
    // نسبت علوفه به کنسانتره (برای نشخوارکنندگان)
    val minForagePercent: Double = 0.0,
    val maxForagePercent: Double = 100.0,
    
    // منبع استاندارد
    val source: String = "", // NRC, NASEM, Hy-Line, Ross, etc.
    val sourceVersion: String = "",
    val notes: String = ""
)
