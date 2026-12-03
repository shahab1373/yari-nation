package com.yariration.domain.usecase

import com.yariration.data.local.entities.Ingredient
import com.yariration.domain.model.FormulatedIngredient
import com.yariration.domain.model.NutritionalAnalysis
import javax.inject.Inject
import kotlin.math.abs

/**
 * محاسبه تحلیل غذایی یک جیره
 */
class AnalyzeRationUseCase @Inject constructor() {
    
    /**
     * تحلیل غذایی جیره بر اساس اجزای آن
     * 
     * @param ingredients لیست اجزای جیره با درصد هر یک
     * @param allIngredients تمام مواد اولیه موجود در پایگاه داده
     * @return تحلیل غذایی جیره
     */
    fun execute(
        ingredients: List<FormulatedIngredient>,
        allIngredients: List<Ingredient>
    ): NutritionalAnalysis {
        
        if (ingredients.isEmpty()) {
            return NutritionalAnalysis()
        }
        
        // ایجاد نقشه برای دسترسی سریع به اطلاعات مواد اولیه
        val ingredientMap = allIngredients.associateBy { it.id }
        
        var totalDM = 0.0
        var totalCP = 0.0
        var totalME = 0.0
        var totalNE = 0.0
        var totalFat = 0.0
        var totalFiber = 0.0
        var totalNDF = 0.0
        var totalADF = 0.0
        var totalCa = 0.0
        var totalP = 0.0
        var totalLysine = 0.0
        var totalMethionine = 0.0
        var totalNa = 0.0
        var totalMg = 0.0
        
        // محاسبه مجموع هر مغذی
        for (formulated in ingredients) {
            val ingredient = ingredientMap[formulated.ingredientId] ?: continue
            val weight = formulated.amountKgPer100Kg / 100.0 // تبدیل به نسبت
            
            // تبدیل به مبنای ماده خشک در صورت نیاز
            val dmFactor = if (ingredient.basisType == "DM") {
                ingredient.dryMatter / 100.0
            } else {
                1.0
            }
            
            totalDM += weight * ingredient.dryMatter
            totalCP += weight * ingredient.crudeProtein * dmFactor
            totalME += weight * (ingredient.metabolizableEnergy ?: 0.0) * dmFactor
            totalNE += weight * (ingredient.netEnergy ?: 0.0) * dmFactor
            totalFat += weight * (ingredient.crudeFat ?: 0.0) * dmFactor
            totalFiber += weight * (ingredient.crudeFiber ?: 0.0) * dmFactor
            totalNDF += weight * (ingredient.ndf ?: 0.0) * dmFactor
            totalADF += weight * (ingredient.adf ?: 0.0) * dmFactor
            totalCa += weight * (ingredient.calcium ?: 0.0) * dmFactor
            totalP += weight * (ingredient.phosphorus ?: 0.0) * dmFactor
            totalLysine += weight * (ingredient.lysine ?: 0.0) * dmFactor
            totalMethionine += weight * (ingredient.methionine ?: 0.0) * dmFactor
            totalNa += weight * (ingredient.sodium ?: 0.0) * dmFactor
            totalMg += weight * (ingredient.magnesium ?: 0.0) * dmFactor
        }
        
        // محاسبه درصدها بر مبنای ماده خشک
        val cpPercentage = if (totalDM > 0) (totalCP / totalDM) * 100 else 0.0
        val caPercentage = if (totalDM > 0) (totalCa / totalDM) * 100 else 0.0
        val pPercentage = if (totalDM > 0) (totalP / totalDM) * 100 else 0.0
        val ndfPercentage = if (totalDM > 0) (totalNDF / totalDM) * 100 else 0.0
        val adfPercentage = if (totalDM > 0) (totalADF / totalDM) * 100 else 0.0
        val lysinePercentage = if (totalDM > 0) (totalLysine / totalDM) * 100 else 0.0
        val methioninePercentage = if (totalDM > 0) (totalMethionine / totalDM) * 100 else 0.0
        
        return NutritionalAnalysis(
            dryMatter = totalDM,
            crudeProtein = totalCP,
            metabolizableEnergy = totalME,
            netEnergy = totalNE,
            crudeFat = totalFat,
            crudeFiber = totalFiber,
            ndf = totalNDF,
            adf = totalADF,
            calcium = totalCa,
            phosphorus = totalP,
            lysine = totalLysine,
            methionine = totalMethionine,
            sodium = totalNa,
            magnesium = totalMg,
            cpPercentage = cpPercentage,
            caPercentage = caPercentage,
            pPercentage = pPercentage,
            ndfPercentage = ndfPercentage,
            adfPercentage = adfPercentage,
            lysinePercentage = lysinePercentage,
            methioninePercentage = methioninePercentage
        )
    }
    
    /**
     * مقایسه تحلیل با نیازها و شناسایی کمبودها یا مازادها
     */
    fun compareWithRequirements(
        analysis: NutritionalAnalysis,
        minCP: Double? = null,
        maxCP: Double? = null,
        minME: Double? = null,
        maxME: Double? = null,
        minCa: Double? = null,
        maxCa: Double? = null,
        minP: Double? = null,
        maxP: Double? = null,
        minNdf: Double? = null,
        maxNdf: Double? = null,
        minLysine: Double? = null,
        minMethionine: Double? = null
    ): NutritionalAnalysis {
        
        val deficiencies = mutableListOf<String>()
        val excesses = mutableListOf<String>()
        var meetsRequirements = true
        
        // بررسی پروتئین خام
        minCP?.let {
            if (analysis.cpPercentage < it) {
                deficiencies.add("پروتئین خام: ${String.format("%.2f", analysis.cpPercentage)}% (حداقل: ${String.format("%.2f", it)}%)")
                meetsRequirements = false
            }
        }
        maxCP?.let {
            if (analysis.cpPercentage > it) {
                excesses.add("پروتئین خام: ${String.format("%.2f", analysis.cpPercentage)}% (حداکثر: ${String.format("%.2f", it)}%)")
            }
        }
        
        // بررسی انرژی
        minME?.let {
            if (analysis.metabolizableEnergy < it) {
                deficiencies.add("انرژی قابل سوخت‌وساز: ${String.format("%.0f", analysis.metabolizableEnergy)} (حداقل: ${String.format("%.0f", it)})")
                meetsRequirements = false
            }
        }
        
        // بررسی کلسیم
        minCa?.let {
            if (analysis.caPercentage < it) {
                deficiencies.add("کلسیم: ${String.format("%.2f", analysis.caPercentage)}% (حداقل: ${String.format("%.2f", it)}%)")
                meetsRequirements = false
            }
        }
        maxCa?.let {
            if (analysis.caPercentage > it) {
                excesses.add("کلسیم: ${String.format("%.2f", analysis.caPercentage)}% (حداکثر: ${String.format("%.2f", it)}%)")
            }
        }
        
        // بررسی فسفر
        minP?.let {
            if (analysis.pPercentage < it) {
                deficiencies.add("فسفر: ${String.format("%.2f", analysis.pPercentage)}% (حداقل: ${String.format("%.2f", it)}%)")
                meetsRequirements = false
            }
        }
        maxP?.let {
            if (analysis.pPercentage > it) {
                excesses.add("فسفر: ${String.format("%.2f", analysis.pPercentage)}% (حداکثر: ${String.format("%.2f", it)}%)")
            }
        }
        
        // بررسی NDF
        minNdf?.let {
            if (analysis.ndfPercentage < it) {
                deficiencies.add("NDF: ${String.format("%.2f", analysis.ndfPercentage)}% (حداقل: ${String.format("%.2f", it)}%)")
                meetsRequirements = false
            }
        }
        maxNdf?.let {
            if (analysis.ndfPercentage > it) {
                excesses.add("NDF: ${String.format("%.2f", analysis.ndfPercentage)}% (حداکثر: ${String.format("%.2f", it)}%)")
            }
        }
        
        // بررسی لیزین
        minLysine?.let {
            if (analysis.lysinePercentage < it) {
                deficiencies.add("لیزین: ${String.format("%.2f", analysis.lysinePercentage)}% (حداقل: ${String.format("%.2f", it)}%)")
                meetsRequirements = false
            }
        }
        
        // بررسی متیونین
        minMethionine?.let {
            if (analysis.methioninePercentage < it) {
                deficiencies.add("متیونین: ${String.format("%.2f", analysis.methioninePercentage)}% (حداقل: ${String.format("%.2f", it)}%)")
                meetsRequirements = false
            }
        }
        
        return analysis.copy(
            meetsRequirements = meetsRequirements,
            deficiencies = deficiencies,
            excesses = excesses
        )
    }
}
