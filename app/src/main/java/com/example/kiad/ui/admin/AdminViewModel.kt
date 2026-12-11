package com.example.kiad.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiad.data.model.Facility
import com.example.kiad.data.model.Review
import com.example.kiad.data.repository.FacilityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {
    private val repository = FacilityRepository()

    private val _facilities = MutableStateFlow<List<Facility>>(emptyList())
    val facilities: StateFlow<List<Facility>> = _facilities.asStateFlow()

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun loadFacilities() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _facilities.value = repository.getAllFacilities()
            } catch (e: Exception) {
                _feedbackMessage.value = e.message ?: "Gagal memuat fasilitas"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveFacility(
        existingId: String?,
        name: String,
        category: String,
        address: String,
        latitude: Double,
        longitude: Double,
        currentRating: Double = 0.0,
        currentTotalReviews: Int = 0
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val facility = Facility(
                id = existingId ?: "",
                name = name.trim(),
                category = category.trim(),
                address = address.trim(),
                latitude = latitude,
                longitude = longitude,
                rating = if (existingId == null) 0.0 else currentRating,
                totalReviews = if (existingId == null) 0 else currentTotalReviews
            )

            val result = if (existingId == null) {
                repository.addFacility(facility)
            } else {
                repository.updateFacility(facility)
            }

            _isLoading.value = false
            result.onSuccess {
                _feedbackMessage.value = if (existingId == null) {
                    "Fasilitas baru ditambahkan"
                } else {
                    "Data fasilitas diperbarui"
                }
                loadFacilities()
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menyimpan fasilitas"
            }
        }
    }

    fun deleteFacility(facilityId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.deleteFacility(facilityId)
            _isLoading.value = false
            result.onSuccess {
                _feedbackMessage.value = "Fasilitas dihapus"
                loadFacilities()
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menghapus fasilitas"
            }
        }
    }

    fun loadReviewsForModeration(facilityId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _reviews.value = repository.getFacilityReviews(facilityId)
            } catch (e: Exception) {
                _feedbackMessage.value = e.message ?: "Gagal memuat ulasan"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteReview(review: Review) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.deleteReviewAndRecalculateRating(review)
            _isLoading.value = false
            result.onSuccess {
                _feedbackMessage.value = "Ulasan dihapus & rating diperbarui"
                loadReviewsForModeration(review.facilityId)
                loadFacilities()
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menghapus ulasan"
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }
}
