package com.example.kiad.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiad.data.model.Facility
import com.example.kiad.data.repository.FacilityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val facilities: List<Facility>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel : ViewModel() {
    private val repository = FacilityRepository()

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Master list dari Firestore (sebelum di-filter)
    private var rawFacilitiesList: List<Facility> = emptyList()

    // State untuk Pencarian & Filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories = listOf("Semua", "Ramp", "Toilet Difabel", "Lift", "Guiding Block")

    fun loadNearbyFacilities(userLat: Double, userLon: Double, radiusKm: Double = 5.0) {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch {
            try {
                rawFacilitiesList = repository.getNearbyFacilities(userLat, userLon, radiusKm)
                applyFilters()
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Gagal memuat data fasilitas")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    fun onCategorySelect(category: String) {
        _selectedCategory.value = category
        applyFilters()
    }

    private fun applyFilters() {
        val query = _searchQuery.value.trim().lowercase()
        val category = _selectedCategory.value

        val filteredList = rawFacilitiesList.filter { facility ->
            val matchesQuery = query.isEmpty() ||
                    facility.name.lowercase().contains(query) ||
                    facility.address.lowercase().contains(query)

            val matchesCategory = category == "Semua" ||
                    facility.category.equals(category, ignoreCase = true)

            matchesQuery && matchesCategory
        }

        _uiState.value = HomeUiState.Success(filteredList)
    }
}
