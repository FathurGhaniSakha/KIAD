package com.example.kiad.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiad.data.model.Review
import com.example.kiad.data.repository.FacilityRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ReviewHistoryState {
    object Loading : ReviewHistoryState()
    data class Success(val reviews: List<Review>) : ReviewHistoryState()
    data class Error(val message: String) : ReviewHistoryState()
}

class ReviewHistoryViewModel : ViewModel() {
    private val repository = FacilityRepository()

    private val _state = MutableStateFlow<ReviewHistoryState>(ReviewHistoryState.Loading)
    val state: StateFlow<ReviewHistoryState> = _state.asStateFlow()

    fun load() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            _state.value = ReviewHistoryState.Error("Anda belum masuk")
            return
        }
        _state.value = ReviewHistoryState.Loading
        viewModelScope.launch {
            _state.value = try {
                ReviewHistoryState.Success(repository.getUserReviews(uid))
            } catch (e: Exception) {
                ReviewHistoryState.Error(e.message ?: "Gagal memuat riwayat ulasan")
            }
        }
    }
}
