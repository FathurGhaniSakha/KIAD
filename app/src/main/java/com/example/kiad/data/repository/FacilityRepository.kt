package com.example.kiad.data.repository

import com.example.kiad.data.model.Facility
import com.example.kiad.data.model.Review
import com.example.kiad.utils.HaversineUtils
import com.example.kiad.utils.RatingCalculator
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FacilityRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val facilitiesCollection = firestore.collection("facilities")
    private val reviewsCollection = firestore.collection("reviews")

    suspend fun getNearbyFacilities(
        userLat: Double,
        userLon: Double,
        radiusKm: Double = 5.0
    ): List<Facility> {
        return try {
            val snapshot = facilitiesCollection.get().await()
            val nearbyList = mutableListOf<Facility>()

            for (document in snapshot.documents) {
                val facility = document.toObject(Facility::class.java)?.copy(id = document.id)
                    ?: continue

                if (facility.latitude == 0.0 && facility.longitude == 0.0) continue

                val distance = HaversineUtils.calculateDistance(
                    lat1 = userLat,
                    lon1 = userLon,
                    lat2 = facility.latitude,
                    lon2 = facility.longitude
                )

                if (distance <= radiusKm) {
                    nearbyList.add(facility.copy(distanceKm = distance))
                }
            }

            if (nearbyList.isEmpty() && snapshot.isEmpty) {
                getMockFacilities(userLat, userLon, radiusKm)
            } else {
                nearbyList.sortedBy { it.distanceKm }
            }
        } catch (_: Exception) {
            getMockFacilities(userLat, userLon, radiusKm)
        }
    }

    private fun getMockFacilities(userLat: Double, userLon: Double, radiusKm: Double): List<Facility> {
        val mockList = listOf(
            Facility(
                id = "mock_1",
                name = "Perpustakaan Nasional",
                category = "Pendidikan",
                address = "Jl. Medan Merdeka Sel. No.11",
                latitude = -6.1805,
                longitude = 106.8284,
                rating = 4.8,
                totalReviews = 230,
                description = "Pintu masuk tanpa anak tangga, lift di setiap lantai, dan toilet aksesibel tersedia.",
                operationalHours = "Buka · 08.00–16.00 WIB"
            ),
            Facility(
                id = "mock_2",
                name = "Stasiun Gambir",
                category = "Transportasi",
                address = "Gambir, Jakarta Pusat",
                latitude = -6.1767,
                longitude = 106.8306,
                rating = 4.5,
                totalReviews = 150,
                description = "Tersedia ram kursi roda, lift khusus difabel, dan petugas layanan prioritas.",
                operationalHours = "Buka 24 Jam"
            ),
            Facility(
                id = "mock_3",
                name = "Taman Suropati",
                category = "Fasilitas Umum",
                address = "Menteng, Jakarta Pusat",
                latitude = -6.1950,
                longitude = 106.8350,
                rating = 4.7,
                totalReviews = 98,
                description = "Jalur pejalan kaki / guiding block yang ramah disabilitas dan area duduk yang nyaman.",
                operationalHours = "Buka 24 Jam"
            )
        )

        return mockList.map { facility ->
            val distance = HaversineUtils.calculateDistance(userLat, userLon, facility.latitude, facility.longitude)
            facility.copy(distanceKm = distance)
        }.filter { it.distanceKm <= radiusKm }.sortedBy { it.distanceKm }
    }

    suspend fun getAllFacilities(): List<Facility> {
        return try {
            val snapshot = facilitiesCollection.get().await()
            val list = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Facility::class.java)?.copy(id = doc.id)
            }
            if (list.isEmpty()) {
                getMockFacilities(-6.1754, 106.8272, 100.0)
            } else {
                list
            }
        } catch (_: Exception) {
            getMockFacilities(-6.1754, 106.8272, 100.0)
        }
    }

    suspend fun addFacility(facility: Facility): Result<Unit> {
        return try {
            val docRef = facilitiesCollection.document()
            val newFacility = facility.copy(id = docRef.id)
            docRef.set(newFacility).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateFacility(facility: Facility): Result<Unit> {
        return try {
            if (facility.id.isBlank()) throw Exception("ID fasilitas kosong")
            facilitiesCollection.document(facility.id).set(facility).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteFacility(facilityId: String): Result<Unit> {
        return try {
            facilitiesCollection.document(facilityId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getFacilityReviews(facilityId: String): List<Review> {
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("facilityId", facilityId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Review::class.java)?.copy(id = doc.id)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /** Riwayat ulasan milik seorang pengguna, terbaru di atas (diurutkan di sisi klien agar tidak butuh composite index). */
    suspend fun getUserReviews(userId: String): List<Review> {
        val snapshot = reviewsCollection
            .whereEqualTo("userId", userId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            doc.toObject(Review::class.java)?.copy(id = doc.id)
        }.sortedByDescending { it.timestamp }
    }

    suspend fun addReviewAndUpdateRating(review: Review): Result<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val facilityRef = facilitiesCollection.document(review.facilityId)
                val facilityDoc = transaction.get(facilityRef)

                val (currentRating, currentTotalReviews) = if (facilityDoc.exists()) {
                    val r = facilityDoc.getDouble("rating") ?: 0.0
                    val t = facilityDoc.getLong("totalReviews")?.toInt() ?: 0
                    Pair(r, t)
                } else {
                    Pair(0.0, 0)
                }

                val (newAvgRating, newTotalReviews) = RatingCalculator.addRating(
                    currentRating, currentTotalReviews, review.rating.toDouble()
                )

                val newReviewRef = reviewsCollection.document()
                val reviewWithId = review.copy(id = newReviewRef.id)

                transaction.set(newReviewRef, reviewWithId)

                if (facilityDoc.exists()) {
                    transaction.update(
                        facilityRef,
                        mapOf(
                            "rating" to newAvgRating,
                            "totalReviews" to newTotalReviews
                        )
                    )
                } else {
                    val initialFacilityData = mapOf(
                        "id" to review.facilityId,
                        "rating" to newAvgRating,
                        "totalReviews" to newTotalReviews
                    )
                    transaction.set(facilityRef, initialFacilityData, SetOptions.merge())
                }
            }.await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteReviewAndRecalculateRating(review: Review): Result<Unit> {
        return try {
            firestore.runTransaction { transaction ->
                val reviewRef = reviewsCollection.document(review.id)
                val facilityRef = facilitiesCollection.document(review.facilityId)
                val facilityDoc = transaction.get(facilityRef)

                transaction.delete(reviewRef)

                if (facilityDoc.exists()) {
                    val currentRating = facilityDoc.getDouble("rating") ?: 0.0
                    val currentTotal = facilityDoc.getLong("totalReviews")?.toInt() ?: 0
                    val (newAvgRating, newTotal) = RatingCalculator.removeRating(
                        currentRating, currentTotal, review.rating.toDouble()
                    )

                    transaction.update(
                        facilityRef,
                        mapOf(
                            "rating" to newAvgRating,
                            "totalReviews" to newTotal
                        )
                    )
                }
            }.await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
