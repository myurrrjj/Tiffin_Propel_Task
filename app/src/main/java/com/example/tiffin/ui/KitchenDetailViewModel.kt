package com.example.tiffin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiffin.data.KitchenRepository
import com.example.tiffin.ui.models.Kitchen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KitchenDetailUiState(
    val kitchen: Kitchen? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

class KitchenDetailViewModel(
    private val repository: KitchenRepository,
    private val kitchenId: String
) : ViewModel() {

    private val _state = MutableStateFlow(KitchenDetailUiState())
    val state: StateFlow<KitchenDetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.kitchen(kitchenId) }
                .onSuccess { kitchen ->
                    _state.update {
                        it.copy(
                            kitchen = kitchen,
                            isLoading = false,
                            error = if (kitchen == null) "That kitchen is no longer listed" else null
                        )
                    }
                }
                .onFailure { failure ->
                    if (failure is CancellationException) throw failure
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = failure.message ?: "Could not load this kitchen"
                        )
                    }
                }
        }
    }
}