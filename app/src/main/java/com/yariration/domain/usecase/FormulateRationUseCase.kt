package com.yariration.domain.usecase

import com.yariration.data.local.entities.Ingredient
import com.yariration.data.local.entities.NutritionalRequirement
import com.yariration.domain.model.FormulatedIngredient
import com.yariration.domain.model.FormulationConstraints
import com.yariration.domain.model.RationFormulationResult
import org.apache.commons.math3.optim.PointValuePair
import org.apache.commons.math3.optim.linear.*
import org.apache.commons.math3.optim.nonlinear.scalar.GoalType
import javax.inject.Inject
import kotlin.math.abs

/**
 * فرمولاسیون خودکار جیره با استفاده از برنامه‌ریزی خطی (Linear Programming)
 * 
 * این Use Case از الگوریتم Simplex برای یافتن کم‌هزینه‌ترین جیره استفاده می‌کند
 * که تمام نیازهای غذایی دام را برآورده کند.
 */
class FormulateRationUseCase @Inject constructor(
    private val validateSafetyConstraints: ValidateSafetyConstraintsUseCase,
    private val analyzeRation: AnalyzeRationUseCase,
    private val calculateCost: CalculateRationCostUseCase
) {
    
    companion object {
        private const val TOLERANCE = 0.01 // تلرانس برای محدودیت‌ها
        private const val MIN_INGREDIENT_PERCENTAGE = 0.1 // حداقل درصد برای اینکه یک ماده در فرمول لحاظ شود
    }
    
    /**
     * فرمولاسیون خودکار جیره
     * 
     * @param availableIngredients مواد اولیه موجود
     * @param animalType نوع دام
     * @param requirement نیازهای غذایی
     * @param constraints محدودیت‌های اضافی
     */
    fun execute(
        availableIngredients: List<Ingredient>,
        animalType: String,
        requirement: NutritionalRequirement,
        constraints: FormulationConstraints = FormulationConstraints()
    ): RationFormulationResult {
        
        try {
            // فیلتر کردن مواد مناسب برای نوع دام
            val suitableIngredients = filterSuitableIngredients(availableIngredients, animalType)
            
            if (suitableIngredients.isEmpty()) {
                return RationFormulationResult(
                    success = false,
                    errorMessage = "هیچ ماده اولیه‌ای برای این نوع دام موجود نیست"
                )
            }
            
            if (suitableIngredients.size < 3) {
                return RationFormulationResult(
                    success = false,
                    errorMessage = "برای فرمولاسیون حداقل 3 ماده اولیه مناسب نیاز است"
                )
            }
            
            // ساخت مسئله LP
            val lpProblem = buildLPProblem(suitableIngredients, requirement, constraints, animalType)
            
            if (!lpProblem.isValid) {
                return RationFormulationResult(
                    success = false,
                    errorMessage = lpProblem.errorMessage ?: "خطا در ساخت مسئله بهینه‌سازی"
                )
            }
            
            // حل مسئله
            val solver = SimplexSolver()
            val solution: PointValuePair = try {
                solver.optimize(
                    lpProblem.objectiveFunction!!,
                    LinearConstraintSet(lpProblem.constraints),
                    GoalType.MINIMIZE,
                    NonNegativeConstraint(true)
                )
            } catch (e: NoFeasibleSolutionException) {
                return RationFormulationResult(
                    success = false,
                    errorMessage = "راه‌حل امکان‌پذیری برای این محدودیت‌ها یافت نشد. لطفاً محدودیت‌ها را کاهش دهید یا مواد بیشتری اضافه کنید."
                )
            } catch (e: UnboundedSolutionException) {
                return RationFormulationResult(
                    success = false,
                    errorMessage = "مسئله نامحدود است. لطفاً محدودیت‌های بیشتری اضافه کنید."
                )
            } catch (e: Exception) {
                return RationFormulationResult(
                    success = false,
                    errorMessage = "خطا در حل مسئله: ${e.message}"
                )
            }
            
            // پردازش نتیجه
            val result = processSolution(solution, suitableIngredients, animalType)
            
            return result
            
        } catch (e: Exception) {
            return RationFormulationResult(
                success = false,
                errorMessage = "خطای غیرمنتظره: ${e.message}"
            )
        }
    }
    
    /**
     * فیلتر کردن مواد مناسب برای نوع دام
     */
    private fun filterSuitableIngredients(
        ingredients: List<Ingredient>,
        animalType: String
    ): List<Ingredient> {
        return ingredients.filter { ingredient ->
            ingredient.isActive && when (animalType.lowercase()) {
                "cattle" -> ingredient.suitableForCattle
                "sheep" -> ingredient.suitableForSheep
                "goat" -> ingredient.suitableForGoat
                "horse" -> ingredient.suitableForHorse
                "rabbit" -> ingredient.suitableForRabbit
                "chicken", "turkey" -> ingredient.suitableForPoultry
                else -> true
            }
        }
    }
    
    /**
     * ساخت مسئله LP
     */
    private fun buildLPProblem(
        ingredients: List<Ingredient>,
        requirement: NutritionalRequirement,
        constraints: FormulationConstraints,
        animalType: String
    ): LPProblem {
        
        val n = ingredients.size
        
        // تابع هدف: مینیمم کردن هزینه
        // هزینه هر ماده = قیمت × درصد
        val costCoefficients = DoubleArray(n) { i ->
            val ingredient = ingredients[i]
            // تبدیل هزینه به مبنای As-Fed
            if (ingredient.basisType == "DM") {
                ingredient.pricePerKg / (ingredient.dryMatter / 100.0)
            } else {
                ingredient.pricePerKg
            }
        }
        
        val objectiveFunction = LinearObjectiveFunction(costCoefficients, 0.0)
        val lpConstraints = mutableListOf<LinearConstraint>()
        
        // محدودیت 1: مجموع درصدها = 100
        val sumConstraint = DoubleArray(n) { 1.0 }
        lpConstraints.add(LinearConstraint(sumConstraint, Relationship.EQ, 100.0))
        
        // محدودیت 2: پروتئین خام
        val minCp = constraints.minCrudeProtein ?: requirement.minCpPercent
        val maxCp = constraints.maxCrudeProtein ?: requirement.maxCpPercent
        
        if (minCp != null) {
            val cpCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                ing.crudeProtein * dmFactor
            }
            lpConstraints.add(LinearConstraint(cpCoefficients, Relationship.GEQ, minCp))
        }
        
        if (maxCp != null) {
            val cpCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                ing.crudeProtein * dmFactor
            }
            lpConstraints.add(LinearConstraint(cpCoefficients, Relationship.LEQ, maxCp))
        }
        
        // محدودیت 3: انرژی قابل سوخت‌وساز (ME)
        val minMe = constraints.minMetabolizableEnergy ?: requirement.minMeConcentration
        if (minMe != null && minMe > 0) {
            val meCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.metabolizableEnergy ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(meCoefficients, Relationship.GEQ, minMe))
        }
        
        // محدودیت 4: انرژی خالص (NE) برای نشخوارکنندگان
        val minNe = constraints.minNetEnergy
        if (minNe != null && minNe > 0 && animalType in listOf("cattle", "sheep", "goat")) {
            val neCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.netEnergy ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(neCoefficients, Relationship.GEQ, minNe))
        }
        
        // محدودیت 5: کلسیم
        val minCa = constraints.minCalcium ?: requirement.minCaPercent
        val maxCa = constraints.maxCalcium ?: requirement.maxCaPercent
        
        if (minCa != null) {
            val caCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.calcium ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(caCoefficients, Relationship.GEQ, minCa))
        }
        
        if (maxCa != null) {
            val caCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.calcium ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(caCoefficients, Relationship.LEQ, maxCa))
        }
        
        // محدودیت 6: فسفر
        val minP = constraints.minPhosphorus ?: requirement.minPPercent
        val maxP = constraints.maxPhosphorus ?: requirement.maxPPercent
        
        if (minP != null) {
            val pCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.phosphorus ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(pCoefficients, Relationship.GEQ, minP))
        }
        
        if (maxP != null) {
            val pCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.phosphorus ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(pCoefficients, Relationship.LEQ, maxP))
        }
        
        // محدودیت 7: NDF
        val minNdf = constraints.minNdf ?: requirement.minNdfPercent
        val maxNdf = constraints.maxNdf ?: requirement.maxNdfPercent
        
        if (minNdf != null) {
            val ndfCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.ndf ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(ndfCoefficients, Relationship.GEQ, minNdf))
        }
        
        if (maxNdf != null) {
            val ndfCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.ndf ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(ndfCoefficients, Relationship.LEQ, maxNdf))
        }
        
        // محدودیت 8: لیزین (برای طیور)
        val minLysine = constraints.minLysine ?: requirement.lysineRequirement
        if (minLysine != null && animalType in listOf("chicken", "turkey")) {
            val lysineCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.lysine ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(lysineCoefficients, Relationship.GEQ, minLysine))
        }
        
        // محدودیت 9: متیونین (برای طیور)
        val minMethionine = constraints.minMethionine ?: requirement.methionineRequirement
        if (minMethionine != null && animalType in listOf("chicken", "turkey")) {
            val methionineCoefficients = DoubleArray(n) { i ->
                val ing = ingredients[i]
                val dmFactor = if (ing.basisType == "DM") ing.dryMatter / 100.0 else 1.0
                (ing.methionine ?: 0.0) * dmFactor
            }
            lpConstraints.add(LinearConstraint(methionineCoefficients, Relationship.GEQ, minMethionine))
        }
        
        // محدودیت 10: حداقل و حداکثر هر ماده
        for (i in ingredients.indices) {
            val ingredient = ingredients[i]
            
            // حداقل
            ingredient.minPercent?.let { min ->
                val minConstraint = DoubleArray(n) { j -> if (i == j) 1.0 else 0.0 }
                lpConstraints.add(LinearConstraint(minConstraint, Relationship.GEQ, min))
            }
            
            // حداکثر
            ingredient.maxPercent?.let { max ->
                val maxConstraint = DoubleArray(n) { j -> if (i == j) 1.0 else 0.0 }
                lpConstraints.add(LinearConstraint(maxConstraint, Relationship.LEQ, max))
            }
        }
        
        return LPProblem(
            isValid = true,
            objectiveFunction = objectiveFunction,
            constraints = lpConstraints
        )
    }
    
    /**
     * پردازش جواب
     */
    private fun processSolution(
        solution: PointValuePair,
        ingredients: List<Ingredient>,
        animalType: String
    ): RationFormulationResult {
        
        val point = solution.point
        val formulatedIngredients = mutableListOf<FormulatedIngredient>()
        
        // تبدیل جواب به لیست اجزای فرمول شده
        for (i in point.indices) {
            val percentage = point[i]
            if (percentage >= MIN_INGREDIENT_PERCENTAGE) {
                val ingredient = ingredients[i]
                formulatedIngredients.add(
                    FormulatedIngredient(
                        ingredientId = ingredient.id,
                        ingredientName = ingredient.name,
                        amountPercentage = percentage,
                        amountKgPer100Kg = percentage,
                        costPerKg = ingredient.pricePerKg,
                        totalCost = 0.0 // محاسبه می‌شود
                    )
                )
            }
        }
        
        if (formulatedIngredients.isEmpty()) {
            return RationFormulationResult(
                success = false,
                errorMessage = "هیچ ماده‌ای در فرمول نهایی یافت نشد"
            )
        }
        
        // محاسبه هزینه‌ها
        val ingredientsWithCost = calculateCost.breakdownCost(
            formulatedIngredients,
            ingredients,
            100.0
        )
        
        val totalCost = calculateCost.execute(ingredientsWithCost, ingredients, 100.0)
        
        // تحلیل غذایی
        val analysis = analyzeRation.execute(ingredientsWithCost, ingredients)
        
        // بررسی محدودیت‌های ایمنی
        val amountsMap = ingredientsWithCost.associate { it.ingredientId to it.amountPercentage }
        val validation = validateSafetyConstraints.execute(
            ingredients.filter { amountsMap.containsKey(it.id) },
            animalType,
            amountsMap
        )
        
        return RationFormulationResult(
            success = true,
            ingredients = ingredientsWithCost.sortedByDescending { it.amountPercentage },
            totalCost = totalCost,
            nutritionalAnalysis = analysis,
            warnings = validation.warnings
        )
    }
    
    /**
     * کلاس کمکی برای مسئله LP
     */
    private data class LPProblem(
        val isValid: Boolean,
        val errorMessage: String? = null,
        val objectiveFunction: LinearObjectiveFunction? = null,
        val constraints: List<LinearConstraint> = emptyList()
    )
}
