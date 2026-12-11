package com.example.kiad.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiad.data.model.Review
import com.example.kiad.data.repository.AuthRepository
import com.example.kiad.data.repository.FacilityRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val reviews: List<Review>) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

class DetailViewModel : ViewModel() {
    private val repository = FacilityRepository()
    private val authRepository = AuthRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _submitSuccess = MutableStateFlow<Boolean?>(null)
    val submitSuccess: StateFlow<Boolean?> = _submitSuccess.asStateFlow()

    fun loadReviews(facilityId: String) {
        _uiState.value = DetailUiState.Loading
        viewModelScope.launch {
            try {
                val reviews = repository.getFacilityReviews(facilityId)
                _uiState.value = DetailUiState.Success(reviews)
            } catch (e: Exception) {
                _uiState.value = DetailUiState.Error(e.message ?: "Gagal memuat ulasan")
            }
        }
    }

    fun submitReview(facilityId: String, rating: Float, comment: String) {
        _isSubmitting.value = true
        viewModelScope.launch {
            val currentUser = auth.currentUser
            val userId = currentUser?.uid ?: "anonymous_user"

            var userName = currentUser?.displayName ?: ""
            if (userName.isBlank() && currentUser != null) {
                try {
                    val userDoc = authRepository.getUserProfile(currentUser.uid)
                    userName = userDoc?.name ?: ""
                } catch (_: Exception) {}
            }
            if (userName.isBlank()) {
                userName = currentUser?.email?.substringBefore("@") ?: "Pengguna KIAD"
            }

            val review = Review(
                facilityId = facilityId,
                userId = userId,
                userName = userName,
                rating = rating,
                comment = comment,
                timestamp = System.currentTimeMillis()
            )

            val result = repository.addReviewAndUpdateRating(review)
            _isSubmitting.value = false
            if (result.isSuccess) {
                _submitSuccess.value = true
                loadReviews(facilityId)
            } else {
                _submitSuccess.value = false
            }
        }
    }

    fun resetSubmitState() {
        _submitSuccess.value = null
    }
}
