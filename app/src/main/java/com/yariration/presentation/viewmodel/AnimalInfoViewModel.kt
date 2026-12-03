package com.yariration.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yariration.data.local.entities.AnimalInfo
import com.yariration.data.repository.AnimalInfoRepository
import com.yariration.data.repository.NutritionalRequirementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

class AnimalInfoViewModel(
    private val animalInfoRepository: AnimalInfoRepository,
    private val requirementRepository: NutritionalRequirementRepository
) : ViewModel() {

    private val _animalInfoList = MutableStateFlow<List<AnimalInfo>>(emptyList())
    val animalInfoList: StateFlow<List<AnimalInfo>> = _animalInfoList.asStateFlow()

    private val _selectedAnimalInfo = MutableStateFlow<AnimalInfo?>(null)
    val selectedAnimalInfo: StateFlow<AnimalInfo?> = _selectedAnimalInfo.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadAnimalInfoList()
    }

    fun loadAnimalInfoList() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                animalInfoRepository.getAllAnimalInfo().collect { list ->
                    _animalInfoList.value = list
                }
            } catch (e: Exception) {
                _errorMessage.value = "خطا در بارگذاری: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectAnimalInfo(animalInfo: AnimalInfo) {
        _selectedAnimalInfo.value = animalInfo
    }

    fun clearSelection() {
        _selectedAnimalInfo.value = null
    }

    fun saveAnimalInfo(animalInfo: AnimalInfo) {
        viewModelScope.launch {
            try {
                if (animalInfo.id == 0L) {
                    animalInfoRepository.insertAnimalInfo(animalInfo)
                } else {
                    animalInfoRepository.updateAnimalInfo(animalInfo)
                }
                loadAnimalInfoList()
                clearSelection()
            } catch (e: Exception) {
                _errorMessage.value = "خطا در ذخیره: ${e.message}"
            }
        }
    }

    fun deleteAnimalInfo(animalInfo: AnimalInfo) {
        viewModelScope.launch {
            try {
                animalInfoRepository.deleteAnimalInfo(animalInfo)
                loadAnimalInfoList()
                clearSelection()
            } catch (e: Exception) {
                _errorMessage.value = "خطا در حذف: ${e.message}"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
