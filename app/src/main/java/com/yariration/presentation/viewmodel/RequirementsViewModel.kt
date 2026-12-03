package com.yariration.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yariration.data.local.AppDatabase
import com.yariration.data.repository.NutritionalRequirementRepository
import com.yariration.presentation.screens.requirements.RequirementItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel برای مدیریت استانداردهای تغذیه‌ای
 */
class RequirementsViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: NutritionalRequirementRepository
    
    private val _requirements = MutableStateFlow<List<RequirementItem>>(emptyList())
    val requirements: StateFlow<List<RequirementItem>> = _requirements.asStateFlow()
    
    private val _selectedSpecies = MutableStateFlow<String?>(null)
    val selectedSpecies: StateFlow<String?> = _selectedSpecies.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        val database = AppDatabase.getInstance(application)
        repository = NutritionalRequirementRepository(database.nutritionalRequirementDao())
    }
    
    /**
     * بارگذاری استانداردهای تغذیه‌ای
     */
    fun loadRequirements() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.getAllRequirements().collect { entities ->
                    _requirements.value = entities.map { entity ->
                        RequirementItem(
                            id = entity.id,
                            species = entity.species,
                            speciesNameFa = getSpeciesNameFa(entity.species),
                            stage = entity.stage,
                            standard = entity.standard,
                            cpMin = entity.cpMin,
                            cpMax = entity.cpMax,
                            meMin = entity.meMin,
                            meMax = entity.meMax,
                            neMin = entity.neMin,
                            neMax = entity.neMax,
                            caMin = entity.caMin,
                            caMax = entity.caMax,
                            pMin = entity.pMin,
                            pMax = entity.pMax,
                            ndfMax = entity.ndfMax,
                            adfMax = entity.adfMax,
                            lysMin = entity.lysMin,
                            metMin = entity.metMin,
                            description = getDescription(entity.species, entity.stage)
                        )
                    }.let { allRequirements ->
                        // فیلتر بر اساس گونه انتخاب شده
                        if (_selectedSpecies.value != null) {
                            allRequirements.filter { it.species == _selectedSpecies.value }
                        } else {
                            allRequirements
                        }
                    }
                }
            } catch (e: Exception) {
                // خطا در بارگذاری
                _requirements.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * فیلتر بر اساس گونه
     */
    fun filterBySpecies(species: String?) {
        _selectedSpecies.value = species
        loadRequirements()
    }
    
    /**
     * تبدیل کد گونه به نام فارسی
     */
    private fun getSpeciesNameFa(species: String): String {
        return when (species) {
            "DAIRY_CATTLE" -> "گاو شیری"
            "BEEF_CATTLE" -> "گاو گوشتی"
            "SHEEP_LAMB" -> "گوسفند بره"
            "SHEEP_ADULT" -> "گوسفند بالغ"
            "LAYER" -> "مرغ تخم‌گذار"
            "BROILER_STARTER" -> "جوجه گوشتی (استارتر)"
            "BROILER_GROWER" -> "جوجه گوشتی (گرور)"
            "BROILER_FINISHER" -> "جوجه گوشتی (فینیشر)"
            else -> species
        }
    }
    
    /**
     * توضیحات تکمیلی برای هر استاندارد
     */
    private fun getDescription(species: String, stage: String): String {
        return when (species) {
            "DAIRY_CATTLE" -> "استاندارد NRC 2001 برای گاو شیری هلشتاین با تولید 30-35 کیلوگرم شیر در روز"
            "BEEF_CATTLE" -> "استاندارد NASEM 2016 برای گاو گوشتی در مرحله رشد با افزایش وزن 1.2-1.5 کیلوگرم در روز"
            "SHEEP_LAMB" -> "استاندارد NRC 2007 برای بره در مرحله رشد (20-40 کیلوگرم)"
            "SHEEP_ADULT" -> "استاندارد NRC 2007 برای گوسفند بالغ در مرحله نگهداری"
            "LAYER" -> "استاندارد Hy-Line 2021 برای مرغ تخم‌گذار با تولید 80-95 درصد"
            "BROILER_STARTER" -> "استاندارد Ross 308 برای جوجه گوشتی روزهای 0-10"
            "BROILER_GROWER" -> "استاندارد Ross 308 برای جوجه گوشتی روزهای 11-24"
            "BROILER_FINISHER" -> "استاندارد Ross 308 برای جوجه گوشتی روزهای 25-42"
            else -> "استاندارد تغذیه‌ای معتبر بین‌المللی"
        }
    }
}
