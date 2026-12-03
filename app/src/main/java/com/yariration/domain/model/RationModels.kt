package com.yariration.domain.model

/**
 * نتیجه فرمولاسیون جیره
 */
data class RationFormulationResult(
    val success: Boolean,
    val errorMessage: String? = null,
    val ingredients: List<FormulatedIngredient> = emptyList(),
    val totalCost: Double = 0.0,
    val nutritionalAnalysis: NutritionalAnalysis? = null,
    val warnings: List<String> = emptyList()
)

/**
 * ماده اولیه فرمول شده با مقدار آن
 */
data class FormulatedIngredient(
    val ingredientId: Long,
    val ingredientName: String,
    val amountPercentage: Double, // درصد از جیره
    val amountKgPer100Kg: Double, // کیلوگرم در هر 100 کیلوگرم جیره
    val costPerKg: Double,
    val totalCost: Double
)

/**
 * تحلیل غذایی یک جیره
 */
data class NutritionalAnalysis(
    val dryMatter: Double = 0.0,
    val crudeProtein: Double = 0.0,
    val metabolizableEnergy: Double = 0.0,
    val netEnergy: Double = 0.0,
    val crudeFat: Double = 0.0,
    val crudeFiber: Double = 0.0,
    val ndf: Double = 0.0,
    val adf: Double = 0.0,
    val calcium: Double = 0.0,
    val phosphorus: Double = 0.0,
    val lysine: Double = 0.0,
    val methionine: Double = 0.0,
    val sodium: Double = 0.0,
    val magnesium: Double = 0.0,
    
    // مقایسه با نیازها
    val cpPercentage: Double = 0.0,
    val caPercentage: Double = 0.0,
    val pPercentage: Double = 0.0,
    val ndfPercentage: Double = 0.0,
    val adfPercentage: Double = 0.0,
    val lysinePercentage: Double = 0.0,
    val methioninePercentage: Double = 0.0,
    
    val meetsRequirements: Boolean = true,
    val deficiencies: List<String> = emptyList(),
    val excesses: List<String> = emptyList()
)

/**
 * محدودیت‌های فرمولاسیون
 */
data class FormulationConstraints(
    val minCrudeProtein: Double? = null,
    val maxCrudeProtein: Double? = null,
    val minMetabolizableEnergy: Double? = null,
    val maxMetabolizableEnergy: Double? = null,
    val minNetEnergy: Double? = null,
    val maxNetEnergy: Double? = null,
    val minCalcium: Double? = null,
    val maxCalcium: Double? = null,
    val minPhosphorus: Double? = null,
    val maxPhosphorus: Double? = null,
    val minNdf: Double? = null,
    val maxNdf: Double? = null,
    val minAdf: Double? = null,
    val maxAdf: Double? = null,
    val minLysine: Double? = null,
    val minMethionine: Double? = null,
    val minCaToP: Double? = null,
    val maxCaToP: Double? = null,
    val minForagePercent: Double? = null,
    val maxForagePercent: Double? = null
)
