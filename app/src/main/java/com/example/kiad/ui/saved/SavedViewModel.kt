package com.example.kiad.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiad.data.model.Facility
import com.example.kiad.data.repository.SavedRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SavedUiState {
    object Loading : SavedUiState()
    object NotLoggedIn : SavedUiState()
    data class Success(val facilities: List<Facility>) : SavedUiState()
    data class Error(val message: String) : SavedUiState()
}

class SavedViewModel : ViewModel() {
    private val repository = SavedRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow<SavedUiState>(SavedUiState.Loading)
    val uiState: StateFlow<SavedUiState> = _uiState.asStateFlow()

    fun loadSaved() {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            _uiState.value = SavedUiState.NotLoggedIn
            return
        }
        _uiState.value = SavedUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                SavedUiState.Success(repository.getSavedFacilities(uid))
            } catch (e: Exception) {
                SavedUiState.Error(e.message ?: "Gagal memuat daftar tersimpan")
            }
        }
    }

    fun remove(facility: Facility) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                repository.remove(uid, facility.id)
            } finally {
                loadSaved()
            }
        }
    }
}
