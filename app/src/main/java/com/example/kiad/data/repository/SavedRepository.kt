package com.example.kiad.data.repository

import com.example.kiad.data.model.Facility
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Menyimpan daftar fasilitas favorit milik pengguna di sub-koleksi
 * users/{uid}/saved/{facilityId} pada Firestore.
 */
class SavedRepository {
    private val firestore = FirebaseFirestore.getInstance()

    private fun savedCollection(uid: String) =
        firestore.collection("users").document(uid).collection("saved")

    suspend fun getSavedFacilities(uid: String): List<Facility> {
        val snapshot = savedCollection(uid).get().await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toObject(Facility::class.java)?.copy(id = doc.id)
        }.sortedBy { it.name }
    }

    suspend fun isSaved(uid: String, facilityId: String): Boolean {
        return savedCollection(uid).document(facilityId).get().await().exists()
    }

    suspend fun save(uid: String, facility: Facility) {
        savedCollection(uid).document(facility.id).set(facility).await()
    }

    suspend fun remove(uid: String, facilityId: String) {
        savedCollection(uid).document(facilityId).delete().await()
    }
}
