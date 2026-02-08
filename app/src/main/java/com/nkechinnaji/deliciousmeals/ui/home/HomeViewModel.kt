package com.nkechinnaji.deliciousmeals.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nkechinnaji.deliciousmeals.data.model.Category
import com.nkechinnaji.deliciousmeals.data.model.Meal
import com.nkechinnaji.deliciousmeals.data.repository.TheMealDbRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val searchQuery: String = "",
    val fullCategories: List<Category> = emptyList(),
    val selectedCategory: String? = null,
    val trendingMeals: List<Meal> = emptyList(),
    val meals: List<Meal> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingTrending: Boolean = false,
    val error: String? = null,
)

class HomeViewModel(
    private val repository: TheMealDbRepository = TheMealDbRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadFullCategories()
        loadTrendingMeals()
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        if (query.length >= 2) {
            searchMeals(query)
        } else if (query.isEmpty()) {
            _uiState.update { it.copy(meals = emptyList()) }
        }
    }

    fun selectCategory(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
        if (category != null) {
            loadMealsByCategory(category)
        } else {
            _uiState.update { it.copy(meals = emptyList()) }
        }
    }

    fun refresh() {
        loadFullCategories()
        loadTrendingMeals()
        if (_uiState.value.searchQuery.length >= 2) {
            searchMeals(_uiState.value.searchQuery)
        } else if (_uiState.value.selectedCategory != null) {
            loadMealsByCategory(_uiState.value.selectedCategory!!)
        }
    }

    private fun loadFullCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(error = null) }
            runCatching {
                repository.getCategories()
            }.onSuccess { list ->
                _uiState.update { it.copy(fullCategories = list) }
            }.onFailure { error ->
                _uiState.update { it.copy(error = error.message) }
            }
        }
    }

    private fun loadTrendingMeals() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTrending = true) }
            runCatching {
                repository.getLatestMeals().take(10)
            }.onSuccess { meals ->
                val list = if (meals.isEmpty()) loadTrendingFallback() else meals
                _uiState.update {
                    it.copy(trendingMeals = list, isLoadingTrending = false)
                }
            }.onFailure {
                val list = runCatching { loadTrendingFallback() }.getOrElse { emptyList() }
                _uiState.update {
                    it.copy(trendingMeals = list, isLoadingTrending = false)
                }
            }
        }
    }

    private suspend fun loadTrendingFallback(): List<Meal> =
        (repository.filterByCategory("Beef") + repository.filterByCategory("Chicken").take(6))
            .distinctBy { m -> m.idMeal }.take(10)

    private fun searchMeals(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                repository.searchByName(query)
            }.onSuccess { meals ->
                _uiState.update {
                    it.copy(meals = meals, isLoading = false)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, error = error.message)
                }
            }
        }
    }

    private fun loadMealsByCategory(category: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                repository.filterByCategory(category)
            }.onSuccess { meals ->
                _uiState.update {
                    it.copy(meals = meals, isLoading = false)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, error = error.message)
                }
            }
        }
    }
}
