package com.example.tiffin.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiffin.data.KitchenRepository
import com.example.tiffin.ui.models.Cuisine
import com.example.tiffin.ui.models.Kitchen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KitchenListUiState(
    val kitchens: List<Kitchen> = emptyList(),
    val query: String = "",
    val filters: Set<KitchenFilter> = emptySet(),
    val cuisines: Set<Cuisine> = emptySet(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val activeFilterCount: Int get() = filters.size + cuisines.size
}

class KitchenListViewModel(
    private val repository: KitchenRepository,
    private val savedState: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(
        KitchenListUiState(
            query = savedState[QUERY] ?: "",
            filters = savedState.get<List<String>>(FILTERS).orEmpty().toFilters(),
            cuisines = savedState.get<List<String>>(CUISINES).orEmpty().toCuisines()
        )
    )
    val state: StateFlow<KitchenListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value) }
        savedState[QUERY] = value
    }

    fun onToggleFilter(filter: KitchenFilter) {
        _state.update { it.copy(filters = it.filters.toggled(filter)) }
        savedState[FILTERS] = _state.value.filters.map { it.name }
    }

    fun onToggleCuisine(cuisine: Cuisine) {
        _state.update { it.copy(cuisines = it.cuisines.toggled(cuisine)) }
        savedState[CUISINES] = _state.value.cuisines.map { it.name }
    }

    fun onClearFilters() {
        _state.update { it.copy(filters = emptySet(), cuisines = emptySet()) }
        savedState[FILTERS] = emptyList<String>()
        savedState[CUISINES] = emptyList<String>()
    }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.kitchens() }
                .onSuccess { kitchens -> _state.update { it.copy(kitchens = kitchens, isLoading = false) } }
                .onFailure { failure ->
                    if (failure is CancellationException) throw failure
                    _state.update {
                        it.copy(isLoading = false, error = failure.message ?: "Could not load kitchens")
                    }
                }
        }
    }

    private fun <T> Set<T>.toggled(value: T): Set<T> = if (contains(value)) this - value else this + value

    private fun List<String>.toFilters(): Set<KitchenFilter> =
        mapNotNull { name -> KitchenFilter.entries.firstOrNull { it.name == name } }.toSet()

    private fun List<String>.toCuisines(): Set<Cuisine> =
        mapNotNull { name -> Cuisine.entries.firstOrNull { it.name == name } }.toSet()

    companion object {
        private const val QUERY = "query"
        private const val FILTERS = "filters"
        private const val CUISINES = "cuisines"
    }
}
