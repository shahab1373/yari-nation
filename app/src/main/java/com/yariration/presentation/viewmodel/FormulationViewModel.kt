package com.yariration.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yariration.data.local.entities.AnimalInfo
import com.yariration.data.local.entities.Ingredient
import com.yariration.data.local.entities.Ration
import com.yariration.data.repository.AnimalInfoRepository
import com.yariration.data.repository.IngredientRepository
import com.yariration.data.repository.NutritionalRequirementRepository
import com.yariration.data.repository.RationRepository
import com.yariration.domain.model.RationFormulationResult
import com.yariration.domain.usecase.AnalyzeRationUseCase
import com.yariration.domain.usecase.CalculateRationCostUseCase
import com.yariration.domain.usecase.FormulateRationUseCase
import com.yariration.domain.usecase.ValidateSafetyConstraintsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Date

class FormulationViewModel(
    private val ingredientRepository: IngredientRepository,
    private val animalInfoRepository: AnimalInfoRepository,
    private val requirementRepository: NutritionalRequirementRepository,
    private val rationRepository: RationRepository,
    private val formulateUseCase: FormulateRationUseCase,
    private val analyzeUseCase: AnalyzeRationUseCase,
    private val calculateCostUseCase: CalculateRationCostUseCase,
    private val validateSafetyUseCase: ValidateSafetyConstraintsUseCase
) : ViewModel() {

    private val _animalInfoList = MutableStateFlow<List<AnimalInfo>>(emptyList())
    val animalInfoList: StateFlow<List<AnimalInfo>> = _animalInfoList.asStateFlow()

    private val _selectedAnimalInfo = MutableStateFlow<AnimalInfo?>(null)
    val selectedAnimalInfo: StateFlow<AnimalInfo?> = _selectedAnimalInfo.asStateFlow()

    private val _availableIngredients = MutableStateFlow<List<Ingredient>>(emptyList())
    val availableIngredients: StateFlow<List<Ingredient>> = _availableIngredients.asStateFlow()

    private val _selectedIngredients = MutableStateFlow<Map<Long, Double>>(emptyMap())
    val selectedIngredients: StateFlow<Map<Long, Double>> = _selectedIngredients.asStateFlow()

    private val _formulationResult = MutableStateFlow<RationFormulationResult?>(null)
    val formulationResult: StateFlow<RationFormulationResult?> = _formulationResult.asStateFlow()

    private val _isFormulating = MutableStateFlow(false)
    val isFormulating: StateFlow<Boolean> = _isFormulating.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _rationName = MutableStateFlow("")
    val rationName: StateFlow<String> = _rationName.asStateFlow()

    private val _isManualMode = MutableStateFlow(false)
    val isManualMode: StateFlow<Boolean> = _isManualMode.asStateFlow()

    init {
        loadAnimalInfoList()
    }

    private fun loadAnimalInfoList() {
        viewModelScope.launch {
            animalInfoRepository.getAllAnimalInfo().collect { list ->
                _animalInfoList.value = list
            }
        }
    }

    fun selectAnimalInfo(animalInfo: AnimalInfo) {
        _selectedAnimalInfo.value = animalInfo
        loadAvailableIngredients(animalInfo.animalType)
    }

    private fun loadAvailableIngredients(animalType: String) {
        viewModelScope.launch {
            ingredientRepository.getIngredientsForAnimalType(animalType).collect { list ->
                _availableIngredients.value = list
            }
        }
    }

    fun setManualMode(isManual: Boolean) {
        _isManualMode.value = isManual
        if (!isManual) {
            _selectedIngredients.value = emptyMap()
        }
    }

    fun setRationName(name: String) {
        _rationName.value = name
    }

    fun toggleIngredient(ingredientId: Long, percentage: Double) {
        val current = _selectedIngredients.value.toMutableMap()
        if (percentage > 0) {
            current[ingredientId] = percentage
        } else {
            current.remove(ingredientId)
        }
        _selectedIngredients.value = current
    }

    fun formulateAutomatic() {
        viewModelScope.launch {
            val animalInfo = _selectedAnimalInfo.value
            if (animalInfo == null) {
                _errorMessage.value = "لطفا ابتدا اطلاعات دام را انتخاب کنید"
                return@launch
            }

            _isFormulating.value = true
            _errorMessage.value = null

            try {
                // Get requirements
                val requirements = requirementRepository.getRequirementsForAnimal(
                    animalInfo.animalType,
                    animalInfo.weight,
                    animalInfo.productionLevel
                ).first().firstOrNull()

                if (requirements == null) {
                    _errorMessage.value = "نیازهای غذایی برای این دام یافت نشد"
                    return@launch
                }

                // Get available ingredients
                val ingredients = _availableIngredients.value

                if (ingredients.isEmpty()) {
                    _errorMessage.value = "هیچ ماده اولیه‌ای برای این نوع دام موجود نیست"
                    return@launch
                }

                // Validate safety
                val safetyResult = validateSafetyUseCase.execute(
                    ingredients = ingredients,
                    animalType = animalInfo.animalType
                )

                if (safetyResult.criticalErrors.isNotEmpty()) {
                    _errorMessage.value = "خطاهای امنیتی: ${safetyResult.criticalErrors.joinToString(", ")}"
                    return@launch
                }

                // Formulate
                val result = formulateUseCase.execute(
                    ingredients = ingredients,
                    requirements = requirements,
                    animalType = animalInfo.animalType
                )

                _formulationResult.value = result

            } catch (e: Exception) {
                _errorMessage.value = "خطا در فرمولاسیون: ${e.message}"
            } finally {
                _isFormulating.value = false
            }
        }
    }

    fun analyzeManualFormulation() {
        viewModelScope.launch {
            val animalInfo = _selectedAnimalInfo.value
            val selectedIngredients = _selectedIngredients.value

            if (animalInfo == null) {
                _errorMessage.value = "لطفا ابتدا اطلاعات دام را انتخاب کنید"
                return@launch
            }

            if (selectedIngredients.isEmpty()) {
                _errorMessage.value = "لطفا حداقل یک ماده اولیه انتخاب کنید"
                return@launch
            }

            val total = selectedIngredients.values.sum()
            if (total < 99.0 || total > 101.0) {
                _errorMessage.value = "مجموع درصدها باید 100 باشد (فعلی: ${"%.1f".format(total)})"
                return@launch
            }

            _isFormulating.value = true
            _errorMessage.value = null

            try {
                // Get ingredients
                val ingredients = _availableIngredients.value.filter { 
                    selectedIngredients.containsKey(it.id) 
                }

                // Get requirements
                val requirements = requirementRepository.getRequirementsForAnimal(
                    animalInfo.animalType,
                    animalInfo.weight,
                    animalInfo.productionLevel
                ).first().firstOrNull()

                if (requirements == null) {
                    _errorMessage.value = "نیازهای غذایی برای این دام یافت نشد"
                    return@launch
                }

                // Create formulated ingredient list
                val formulatedIngredients = ingredients.map { ingredient ->
                    val percentage = selectedIngredients[ingredient.id] ?: 0.0
                    com.yariration.domain.model.FormulatedIngredient(
                        ingredient = ingredient,
                        percentage = percentage,
                        amountInKg = percentage / 100.0,
                        costPerKg = ingredient.pricePerKg * (percentage / 100.0)
                    )
                }

                // Analyze nutrition
                val analysis = analyzeUseCase.execute(
                    formulatedIngredients = formulatedIngredients,
                    requirements = requirements
                )

                // Calculate cost
                val costBreakdown = calculateCostUseCase.execute(formulatedIngredients)

                // Validate safety
                val safetyResult = validateSafetyUseCase.execute(
                    ingredients = ingredients,
                    animalType = animalInfo.animalType
                )

                _formulationResult.value = RationFormulationResult(
                    formulatedIngredients = formulatedIngredients,
                    nutritionalAnalysis = analysis,
                    totalCostPer100Kg = costBreakdown.totalCost,
                    costBreakdown = costBreakdown.breakdown,
                    safetyWarnings = safetyResult.warnings,
                    isOptimal = false,
                    formulationMethod = "دستی"
                )

            } catch (e: Exception) {
                _errorMessage.value = "خطا در تحلیل: ${e.message}"
            } finally {
                _isFormulating.value = false
            }
        }
    }

    fun saveRation() {
        viewModelScope.launch {
            val result = _formulationResult.value
            val animalInfo = _selectedAnimalInfo.value
            val name = _rationName.value

            if (result == null || animalInfo == null) {
                _errorMessage.value = "فرمولاسیون یا اطلاعات دام موجود نیست"
                return@launch
            }

            if (name.isBlank()) {
                _errorMessage.value = "لطفا نام جیره را وارد کنید"
                return@launch
            }

            try {
                val ration = Ration(
                    name = name,
                    animalType = animalInfo.animalType,
                    animalInfoId = animalInfo.id,
                    totalCostPer100Kg = result.totalCostPer100Kg,
                    createdAt = Date(),
                    notes = "روش: ${result.formulationMethod}"
                )

                rationRepository.insertRationWithIngredients(
                    ration = ration,
                    formulatedIngredients = result.formulatedIngredients
                )

                _errorMessage.value = "جیره با موفقیت ذخیره شد"
                clearFormulation()

            } catch (e: Exception) {
                _errorMessage.value = "خطا در ذخیره جیره: ${e.message}"
            }
        }
    }

    fun clearFormulation() {
        _formulationResult.value = null
        _selectedIngredients.value = emptyMap()
        _rationName.value = ""
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
