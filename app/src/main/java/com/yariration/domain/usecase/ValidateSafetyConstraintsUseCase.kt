package com.yariration.domain.usecase

import com.yariration.data.local.entities.Ingredient
import com.yariration.data.local.entities.NutritionalRequirement
import javax.inject.Inject

/**
 * اعتبارسنجی و بررسی محدودیت‌های ایمنی
 */
class ValidateSafetyConstraintsUseCase @Inject constructor() {
    
    data class ValidationResult(
        val isValid: Boolean,
        val errors: List<String> = emptyList(),
        val warnings: List<String> = emptyList()
    )
    
    /**
     * بررسی محدودیت‌های ایمنی برای یک جیره
     * 
     * @param ingredients مواد اولیه انتخاب شده
     * @param animalType نوع دام
     * @param amounts مقدار هر ماده (درصد)
     */
    fun execute(
        ingredients: List<Ingredient>,
        animalType: String,
        amounts: Map<Long, Double>
    ): ValidationResult {
        
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        
        for (ingredient in ingredients) {
            val amount = amounts[ingredient.id] ?: 0.0
            
            // بررسی مناسب بودن برای نوع دام
            if (!isIngredientSuitableForAnimal(ingredient, animalType)) {
                errors.add("${ingredient.name}: برای ${getAnimalTypeName(animalType)} مجاز نیست")
            }
            
            // بررسی محدودیت حداقل
            ingredient.minPercent?.let { min ->
                if (amount < min && amount > 0) {
                    warnings.add("${ingredient.name}: حداقل ${String.format("%.1f", min)}% توصیه می‌شود (استفاده شده: ${String.format("%.1f", amount)}%)")
                }
            }
            
            // بررسی محدودیت حداکثر
            ingredient.maxPercent?.let { max ->
                if (amount > max) {
                    errors.add("${ingredient.name}: حداکثر ${String.format("%.1f", max)}% مجاز است (استفاده شده: ${String.format("%.1f", amount)}%)")
                }
            }
            
            // بررسی هشدارهای ایمنی خاص
            if (amount > 0 && !ingredient.safetyWarnings.isNullOrBlank()) {
                warnings.add("${ingredient.name}: ${ingredient.safetyWarnings}")
            }
            
            // بررسی‌های خاص برای برخی مواد
            checkSpecialIngredientRules(ingredient, amount, animalType, errors, warnings)
        }
        
        // بررسی مجموع درصدها
        val totalPercentage = amounts.values.sum()
        if (totalPercentage < 99.0 || totalPercentage > 101.0) {
            warnings.add("مجموع درصدها باید 100% باشد (مجموع فعلی: ${String.format("%.1f", totalPercentage)}%)")
        }
        
        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors,
            warnings = warnings
        )
    }
    
    /**
     * بررسی مناسب بودن ماده اولیه برای نوع دام
     */
    private fun isIngredientSuitableForAnimal(ingredient: Ingredient, animalType: String): Boolean {
        return when (animalType.lowercase()) {
            "cattle" -> ingredient.suitableForCattle
            "sheep" -> ingredient.suitableForSheep
            "goat" -> ingredient.suitableForGoat
            "horse" -> ingredient.suitableForHorse
            "rabbit" -> ingredient.suitableForRabbit
            "chicken", "turkey" -> ingredient.suitableForPoultry
            else -> true
        }
    }
    
    /**
     * بررسی‌های خاص برای مواد اولیه ویژه
     */
    private fun checkSpecialIngredientRules(
        ingredient: Ingredient,
        amount: Double,
        animalType: String,
        errors: MutableList<String>,
        warnings: MutableList<String>
    ) {
        // اوره: فقط برای نشخوارکنندگان و با محدودیت شدید
        if (ingredient.nameEn?.contains("Urea", ignoreCase = true) == true) {
            if (animalType !in listOf("cattle", "sheep", "goat")) {
                errors.add("${ingredient.name}: استفاده اوره برای ${getAnimalTypeName(animalType)} کاملاً ممنوع و خطرناک است")
            } else if (amount > 1.5) {
                errors.add("${ingredient.name}: حداکثر 1.5% برای نشخوارکنندگان مجاز است")
            } else if (amount > 1.0) {
                warnings.add("${ingredient.name}: مصرف بالای 1% نیاز به نظارت دقیق دارد")
            }
        }
        
        // پنبه‌دانه: محدودیت گوسیپول
        if (ingredient.nameEn?.contains("Cottonseed", ignoreCase = true) == true) {
            if (amount > 15.0 && animalType in listOf("cattle", "sheep", "goat")) {
                warnings.add("${ingredient.name}: مصرف بیش از 15% ممکن است به دلیل گوسیپول مشکل‌ساز باشد")
            }
        }
        
        // پودر گوشت: ممنوعیت برای نشخوارکنندگان
        if (ingredient.nameEn?.contains("Meat", ignoreCase = true) == true ||
            ingredient.nameEn?.contains("Bone", ignoreCase = true) == true) {
            if (animalType in listOf("cattle", "sheep", "goat")) {
                errors.add("${ingredient.name}: استفاده مواد حیوانی در خوراک نشخوارکنندگان ممنوع است")
            }
        }
        
        // نمک: سمیت در مقادیر بالا
        if (ingredient.nameEn?.contains("Salt", ignoreCase = true) == true) {
            if (amount > 1.0) {
                errors.add("${ingredient.name}: حداکثر 1% مجاز است - مقادیر بیشتر سمی است")
            } else if (amount > 0.5 && animalType == "chicken") {
                warnings.add("${ingredient.name}: برای طیور حداکثر 0.5% توصیه می‌شود")
            }
        }
    }
    
    /**
     * دریافت نام فارسی نوع دام
     */
    private fun getAnimalTypeName(animalType: String): String {
        return when (animalType.lowercase()) {
            "cattle" -> "گاو"
            "sheep" -> "گوسفند"
            "goat" -> "بز"
            "horse" -> "اسب"
            "rabbit" -> "خرگوش"
            "chicken" -> "مرغ"
            "turkey" -> "بوقلمون"
            else -> animalType
        }
    }
    
    /**
     * بررسی نسبت کلسیم به فسفر
     */
    fun validateCaToP(calcium: Double, phosphorus: Double, requirement: NutritionalRequirement?): String? {
        if (phosphorus == 0.0) return null
        
        val ratio = calcium / phosphorus
        
        requirement?.let {
            if (it.caToP_MinRatio != null && ratio < it.caToP_MinRatio) {
                return "نسبت کلسیم به فسفر (${String.format("%.2f", ratio)}) کمتر از حداقل (${it.caToP_MinRatio}) است"
            }
            if (it.caToP_MaxRatio != null && ratio > it.caToP_MaxRatio) {
                return "نسبت کلسیم به فسفر (${String.format("%.2f", ratio)}) بیشتر از حداکثر (${it.caToP_MaxRatio}) است"
            }
        }
        
        // بررسی کلی
        if (ratio < 1.0 || ratio > 7.0) {
            return "نسبت کلسیم به فسفر (${String.format("%.2f", ratio)}) خارج از محدوده طبیعی (1-7:1) است"
        }
        
        return null
    }
}
