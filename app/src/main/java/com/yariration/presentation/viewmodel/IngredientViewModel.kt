package com.yariration.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yariration.data.local.entities.Ingredient
import com.yariration.data.local.entities.PriceHistory
import com.yariration.data.repository.IngredientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

class IngredientViewModel(
    private val repository: IngredientRepository
) : ViewModel() {

    private val _ingredients = MutableStateFlow<List<Ingredient>>(emptyList())
    val ingredients: StateFlow<List<Ingredient>> = _ingredients.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedIngredient = MutableStateFlow<Ingredient?>(null)
    val selectedIngredient: StateFlow<Ingredient?> = _selectedIngredient.asStateFlow()

    private val _priceHistory = MutableStateFlow<List<PriceHistory>>(emptyList())
    val priceHistory: StateFlow<List<PriceHistory>> = _priceHistory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadIngredients()
    }

    fun loadIngredients() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.getAllIngredients().collect { list ->
                    _ingredients.value = list
                }
            } catch (e: Exception) {
                _errorMessage.value = "خطا در بارگذاری مواد اولیه: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchIngredients(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            if (query.isBlank()) {
                loadIngredients()
            } else {
                repository.searchIngredients(query).collect { list ->
                    _ingredients.value = list
                }
            }
        }
    }

    fun filterByCategory(category: String) {
        viewModelScope.launch {
            repository.getIngredientsByCategory(category).collect { list ->
                _ingredients.value = list
            }
        }
    }

    fun selectIngredient(ingredient: Ingredient) {
        _selectedIngredient.value = ingredient
        loadPriceHistory(ingredient.id)
    }

    fun clearSelection() {
        _selectedIngredient.value = null
        _priceHistory.value = emptyList()
    }

    fun saveIngredient(ingredient: Ingredient) {
        viewModelScope.launch {
            try {
                if (ingredient.id == 0L) {
                    repository.insertIngredient(ingredient)
                } else {
                    repository.updateIngredient(ingredient)
                }
                loadIngredients()
                clearSelection()
            } catch (e: Exception) {
                _errorMessage.value = "خطا در ذخیره: ${e.message}"
            }
        }
    }

    fun deleteIngredient(ingredient: Ingredient) {
        viewModelScope.launch {
            try {
                repository.deleteIngredient(ingredient)
                loadIngredients()
                clearSelection()
            } catch (e: Exception) {
                _errorMessage.value = "خطا در حذف: ${e.message}"
            }
        }
    }

    fun updatePrice(ingredientId: Long, newPrice: Double) {
        viewModelScope.launch {
            try {
                repository.updateIngredientPrice(ingredientId, newPrice)
                val priceHistory = PriceHistory(
                    ingredientId = ingredientId,
                    price = newPrice,
                    date = Date()
                )
                repository.insertPriceHistory(priceHistory)
                loadIngredients()
                loadPriceHistory(ingredientId)
            } catch (e: Exception) {
                _errorMessage.value = "خطا در بروزرسانی قیمت: ${e.message}"
            }
        }
    }

    private fun loadPriceHistory(ingredientId: Long) {
        viewModelScope.launch {
            repository.getPriceHistory(ingredientId).collect { history ->
                _priceHistory.value = history
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
