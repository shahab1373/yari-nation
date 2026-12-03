package com.yariration.domain.usecase

import com.yariration.data.local.entities.Ingredient
import com.yariration.domain.model.FormulatedIngredient
import javax.inject.Inject

/**
 * محاسبه هزینه جیره
 */
class CalculateRationCostUseCase @Inject constructor() {
    
    /**
     * محاسبه هزینه کل جیره بر اساس اجزای آن
     * 
     * @param ingredients لیست اجزای فرمول شده
     * @param allIngredients تمام مواد اولیه
     * @param totalWeight وزن کل جیره (پیش‌فرض 100 کیلوگرم)
     * @return هزینه کل به تومان
     */
    fun execute(
        ingredients: List<FormulatedIngredient>,
        allIngredients: List<Ingredient>,
        totalWeight: Double = 100.0
    ): Double {
        
        val ingredientMap = allIngredients.associateBy { it.id }
        var totalCost = 0.0
        
        for (formulated in ingredients) {
            val ingredient = ingredientMap[formulated.ingredientId] ?: continue
            val amount = formulated.amountKgPer100Kg * (totalWeight / 100.0)
            
            // محاسبه هزینه بر مبنای As-Fed (همان‌طور که خورده می‌شود)
            // اگر ماده بر مبنای DM ذخیره شده، باید تبدیل کنیم
            val actualAmount = if (ingredient.basisType == "DM") {
                amount / (ingredient.dryMatter / 100.0)
            } else {
                amount
            }
            
            totalCost += actualAmount * ingredient.pricePerKg
        }
        
        return totalCost
    }
    
    /**
     * محاسبه هزینه هر کیلوگرم جیره
     */
    fun calculateCostPerKg(
        ingredients: List<FormulatedIngredient>,
        allIngredients: List<Ingredient>
    ): Double {
        return execute(ingredients, allIngredients, 1.0)
    }
    
    /**
     * محاسبه هزینه روزانه برای یک دام
     * 
     * @param ingredients اجزای جیره
     * @param allIngredients تمام مواد اولیه
     * @param dailyIntake میزان مصرف روزانه (کیلوگرم)
     */
    fun calculateDailyCost(
        ingredients: List<FormulatedIngredient>,
        allIngredients: List<Ingredient>,
        dailyIntake: Double
    ): Double {
        val costPerKg = calculateCostPerKg(ingredients, allIngredients)
        return costPerKg * dailyIntake
    }
    
    /**
     * تجزیه هزینه به تفکیک هر جزء
     */
    fun breakdownCost(
        ingredients: List<FormulatedIngredient>,
        allIngredients: List<Ingredient>,
        totalWeight: Double = 100.0
    ): List<FormulatedIngredient> {
        
        val ingredientMap = allIngredients.associateBy { it.id }
        
        return ingredients.map { formulated ->
            val ingredient = ingredientMap[formulated.ingredientId]
            if (ingredient != null) {
                val amount = formulated.amountKgPer100Kg * (totalWeight / 100.0)
                val actualAmount = if (ingredient.basisType == "DM") {
                    amount / (ingredient.dryMatter / 100.0)
                } else {
                    amount
                }
                val cost = actualAmount * ingredient.pricePerKg
                
                formulated.copy(
                    costPerKg = ingredient.pricePerKg,
                    totalCost = cost
                )
            } else {
                formulated
            }
        }
    }
}
