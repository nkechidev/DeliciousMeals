package com.nkechinnaji.deliciousmeals.ui.detail

import androidx.lifecycle.SavedStateHandle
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
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

data class CategoryDetailUiState(
    val category: Category? = null,
    val meals: List<Meal> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

class CategoryDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TheMealDbRepository = TheMealDbRepository(),
) : ViewModel() {

    private val categoryName: String = URLDecoder.decode(
        checkNotNull(savedStateHandle["categoryName"]) { "categoryName is required" },
        StandardCharsets.UTF_8.name(),
    )

    private val _uiState = MutableStateFlow(CategoryDetailUiState())
    val uiState: StateFlow<CategoryDetailUiState> = _uiState.asStateFlow()

    init {
        loadCategoryDetail()
    }

    private fun loadCategoryDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val categories = repository.getCategories()
                val category = categories.find { it.strCategory.equals(categoryName, ignoreCase = true) }
                    ?: Category(strCategory = categoryName)
                val meals = repository.filterByCategory(categoryName)
                Pair(category, meals)
            }.onSuccess { (category, meals) ->
                _uiState.update {
                    it.copy(
                        category = category,
                        meals = meals,
                        isLoading = false,
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = error.message,
                    )
                }
            }
        }
    }
}
