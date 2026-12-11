package com.example.kiad.ui.detail

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Accessible
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kiad.data.model.Facility
import com.example.kiad.data.model.Review
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailFacilityScreen(
    facility: Facility,
    viewModel: DetailViewModel = viewModel(),
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val submitSuccess by viewModel.submitSuccess.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    val isBookmarked by viewModel.isBookmarked.collectAsState()
    val message by viewModel.message.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val liveRating = stats?.first ?: facility.rating
    val liveTotalReviews = stats?.second ?: facility.totalReviews

    val brandBlue = Color(0xFF1D63ED)
    val accentGreen = Color(0xFF039855)
    val textDark = Color(0xFF1E293B)
    val textMuted = Color(0xFF64748B)
    val screenBackground = Color(0xFFF5F7FA)

    LaunchedEffect(facility.id) {
        viewModel.loadReviews(facility.id)
        viewModel.loadBookmarkStatus(facility.id)
        viewModel.observeStats(facility.id)
    }

    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(submitSuccess) {
        submitSuccess?.let { success ->
            if (success) {
                Toast.makeText(context, "Ulasan berhasil dikirim!", Toast.LENGTH_SHORT).show()
                showDialog = false
            } else {
                Toast.makeText(context, "Gagal mengirim ulasan", Toast.LENGTH_SHORT).show()
            }
            viewModel.resetSubmitState()
        }
    }

    Scaffold(
        bottomBar = {
            // Bottom CTA Navigation Button
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                tonalElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = {
                            openNavigation(context, facility)
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brandBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Navigasi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(screenBackground)
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Hero Image & Top Buttons Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(Color.DarkGray)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(brandBlue.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                    }

                    // Top Action Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Back Button
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            tonalElevation = 4.dp,
                            modifier = Modifier
                                .size(44.dp)
                                .clickable { onBackClick() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = textDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Bookmark Button
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            tonalElevation = 4.dp,
                            modifier = Modifier
                                .size(44.dp)
                                .clickable { viewModel.toggleBookmark(facility) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Simpan",
                                    tint = if (isBookmarked) brandBlue else textDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Main Facility Info Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-36.dp))
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = facility.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = brandBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = String.format(
                                    Locale.getDefault(),
                                    "%.0f m · %s",
                                    facility.distanceKm * 1000,
                                    facility.address
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = textMuted
                            )
                            Text(
                                text = String.format(Locale.getDefault(), "★ %.1f", liveRating),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = textDark
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = facility.operationalHours,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = accentGreen
                        )
                    }
                }

                // Content Section below card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-20.dp))
                        .padding(horizontal = 20.dp)
                ) {
                    // Fasilitas Aksesibilitas Section
                    Text(
                        text = "Fasilitas aksesibilitas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AccessibilityFeatureItem(
                            icon = Icons.AutoMirrored.Filled.Accessible,
                            label = "Ramp kursi\nroda"
                        )
                        AccessibilityFeatureItem(
                            icon = Icons.Default.Wc,
                            label = "Toilet\naksesibel"
                        )
                        AccessibilityFeatureItem(
                            icon = Icons.Default.SwapVert,
                            label = "Lift\naksesibel"
                        )
                        AccessibilityFeatureItem(
                            icon = Icons.Default.LocalParking,
                            label = "Parkir\nprioritas"
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Tentang Tempat Section
                    Text(
                        text = "Tentang tempat",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = facility.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textMuted
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Lihat N Ulasan Button
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (viewModel.isLoggedIn()) showDialog = true
                                else viewModel.requireLoginMessage()
                            },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        tonalElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tulis ulasan · $liveTotalReviews ulasan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = brandBlue
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = brandBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Reviews List Section
                    Text(
                        text = "Ulasan Komunitas",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    when (val state = uiState) {
                        is DetailUiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is DetailUiState.Error -> {
                            Text(text = state.message, color = MaterialTheme.colorScheme.error)
                        }
                        is DetailUiState.Success -> {
                            if (state.reviews.isEmpty()) {
                                Text(
                                    text = "Belum ada ulasan untuk fasilitas ini. Jadilah yang pertama memberi ulasan!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textMuted
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    for (review in state.reviews) {
                                        ReviewItemCard(review = review)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }

    if (showDialog) {
        AddReviewDialog(
            isSubmitting = isSubmitting,
            onDismiss = { showDialog = false },
            onSubmit = { rating, comment ->
                viewModel.submitReview(facility.id, facility.name, rating, comment)
            }
        )
    }
}

@Composable
fun AccessibilityFeatureItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    val greenBg = Color(0xFFE2FBD7)
    val accentGreen = Color(0xFF039855)
    val textDark = Color(0xFF1E293B)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(greenBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentGreen,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = textDark,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
fun ReviewItemCard(review: Review) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    val textDark = Color(0xFF1E293B)
    val textMuted = Color(0xFF64748B)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = review.userName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                Text(
                    text = dateFormat.format(Date(review.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = textMuted
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFB800),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${review.rating.toInt()}/5",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = review.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = textDark
            )
        }
    }
}

/**
 * Membuka Google Maps dalam mode navigasi menuju koordinat fasilitas.
 * Jika aplikasi Google Maps tidak terpasang, fallback ke URL Google Maps di browser.
 */
private fun openNavigation(context: android.content.Context, facility: Facility) {
    val lat = facility.latitude
    val lon = facility.longitude
    val navIntent = android.content.Intent(
        android.content.Intent.ACTION_VIEW,
        android.net.Uri.parse("google.navigation:q=$lat,$lon&mode=w")
    ).setPackage("com.google.android.apps.maps")
    try {
        context.startActivity(navIntent)
    } catch (_: android.content.ActivityNotFoundException) {
        val webIntent = android.content.Intent(
            android.content.Intent.ACTION_VIEW,
            android.net.Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lon&travelmode=walking")
        )
        try {
            context.startActivity(webIntent)
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada aplikasi peta yang tersedia", Toast.LENGTH_SHORT).show()
        }
    }
}
