package com.example.kiad.ui.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kiad.data.model.Facility

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel = viewModel(),
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val facilities by viewModel.facilities.collectAsState()
    val reviews by viewModel.reviews.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingFacility by remember { mutableStateOf<Facility?>(null) }
    var selectedModerationFacility by remember { mutableStateOf<Facility?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadFacilities()
    }

    LaunchedEffect(facilities) {
        if (selectedModerationFacility == null && facilities.isNotEmpty()) {
            val first = facilities.first()
            selectedModerationFacility = first
            viewModel.loadReviewsForModeration(first.id)
        }
    }

    LaunchedEffect(feedback) {
        feedback?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Admin KIAD") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        editingFacility = null
                        showFormDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Fasilitas")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Kelola Fasilitas") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        selectedModerationFacility?.let {
                            viewModel.loadReviewsForModeration(it.id)
                        }
                    },
                    text = { Text("Moderasi Ulasan") }
                )
            }

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(facilities, key = { it.id }) { facility ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = facility.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${facility.category} • ${facility.address}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "${facility.latitude}, ${facility.longitude}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingFacility = facility
                                            showFormDialog = true
                                        }
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteFacility(facility.id) }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Pilih Fasilitas:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(facilities, key = { it.id }) { facility ->
                            val isSelected = selectedModerationFacility?.id == facility.id
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedModerationFacility = facility
                                    viewModel.loadReviewsForModeration(facility.id)
                                },
                                label = { Text(facility.name) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (reviews.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Tidak ada ulasan pada fasilitas ini.")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(reviews, key = { it.id }) { review ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${review.userName} (★ ${review.rating.toInt()}/5)",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = review.comment,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        IconButton(onClick = { viewModel.deleteReview(review) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Hapus Ulasan",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        FacilityFormDialog(
            initialFacility = editingFacility,
            onDismiss = {
                showFormDialog = false
                editingFacility = null
            },
            onSave = { name, category, address, lat, lon ->
                viewModel.saveFacility(
                    existingId = editingFacility?.id,
                    name = name,
                    category = category,
                    address = address,
                    latitude = lat,
                    longitude = lon,
                    currentRating = editingFacility?.rating ?: 0.0,
                    currentTotalReviews = editingFacility?.totalReviews ?: 0
                )
                showFormDialog = false
                editingFacility = null
            }
        )
    }
}
