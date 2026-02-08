package com.nkechinnaji.deliciousmeals.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nkechinnaji.deliciousmeals.data.model.Meal
import com.nkechinnaji.deliciousmeals.data.repository.TheMealDbRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val meal: Meal? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TheMealDbRepository = TheMealDbRepository(),
) : ViewModel() {

    private val mealId: String = checkNotNull(savedStateHandle["mealId"]) { "mealId is required" }

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        loadMeal()
    }

    private fun loadMeal() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                repository.lookupById(mealId)
            }.onSuccess { meal ->
                _uiState.update {
                    it.copy(meal = meal, isLoading = false)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, error = error.message)
                }
            }
        }
    }
}
