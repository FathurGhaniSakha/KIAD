package com.example.kiad.ui.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Accessible
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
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
import com.example.kiad.data.model.User
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userLat: Double = -7.9542,
    userLon: Double = 112.6143,
    currentUser: User? = null,
    onRefreshLocation: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(),
    onFacilityClick: (Facility) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSavedClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val screenBackground = Color(0xFFF5F7FA)
    val brandBlue = Color(0xFF1D63ED)
    val badgeBgBlue = Color(0xFFDCE7FC)
    val filterGreen = Color(0xFF10B981)
    val textDark = Color(0xFF1E293B)
    val textMuted = Color(0xFF64748B)

    var selectedBottomTab by remember { mutableIntStateOf(0) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(userLat, userLon), 15f)
    }

    LaunchedEffect(userLat, userLon) {
        viewModel.loadNearbyFacilities(userLat, userLon)
        cameraPositionState.animate(
            update = CameraUpdateFactory.newLatLngZoom(LatLng(userLat, userLon), 15f),
            durationMs = 1000
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedBottomTab == 0,
                    onClick = { selectedBottomTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = selectedBottomTab == 1,
                    onClick = {
                        selectedBottomTab = 1
                        onSavedClick()
                    },
                    icon = { Icon(Icons.Default.Bookmark, contentDescription = "Tersimpan") },
                    label = { Text("Tersimpan") }
                )
                NavigationBarItem(
                    selected = selectedBottomTab == 2,
                    onClick = {
                        selectedBottomTab = 2
                        onProfileClick()
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                    label = { Text("Profil") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(screenBackground)
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header Greeting & Profile Accessibility Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val displayName = currentUser?.name?.substringBefore(" ") ?: "Pengunjung"
                    Text(
                        text = "Halo, $displayName 👋",
                        style = MaterialTheme.typography.bodyLarge,
                        color = textMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Mau ke mana hari ini?",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )
                }

                // Accessibility Profile Badge Button
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(badgeBgBlue)
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Accessible,
                        contentDescription = "Aksesibilitas Profil",
                        tint = brandBlue,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Search Bar & Filter Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = {
                        Text(text = "Cari tempat atau fasilitas", color = textMuted)
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = textMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = brandBlue,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = brandBlue
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                )

                // Filter Button (Green Square)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(filterGreen)
                        .clickable {
                            Toast.makeText(context, "Filter kategori aksesibilitas aktif", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Google Maps Preview Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = false,
                            compassEnabled = false,
                            myLocationButtonEnabled = false,
                            mapToolbarEnabled = false
                        )
                    ) {
                        // User Marker
                        Marker(
                            state = MarkerState(position = LatLng(userLat, userLon)),
                            title = "Posisi Anda"
                        )

                        // Facility Markers
                        if (uiState is HomeUiState.Success) {
                            val facilities = (uiState as HomeUiState.Success).facilities
                            for (facility in facilities) {
                                Marker(
                                    state = MarkerState(position = LatLng(facility.latitude, facility.longitude)),
                                    title = facility.name,
                                    snippet = "${facility.category} • ${facility.address}",
                                    onClick = {
                                        onFacilityClick(facility)
                                        true
                                    }
                                )
                            }
                        }
                    }

                    // Map Badge Top-Left ("Pratinjau Peta")
                    Surface(
                        modifier = Modifier
                            .padding(12.dp)
                            .align(Alignment.TopStart),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        tonalElevation = 2.dp
                    ) {
                        Text(
                            text = "Pratinjau Peta",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = textDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    // My Location Button Bottom-Right of Map
                    FloatingActionButton(
                        onClick = {
                            onRefreshLocation()
                            scope.launch {
                                cameraPositionState.animate(
                                    update = CameraUpdateFactory.newLatLngZoom(LatLng(userLat, userLon), 15f),
                                    durationMs = 1000
                                )
                            }
                            viewModel.loadNearbyFacilities(userLat, userLon)
                        },
                        modifier = Modifier
                            .padding(12.dp)
                            .align(Alignment.BottomEnd)
                            .size(44.dp),
                        containerColor = Color.White,
                        contentColor = brandBlue
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Lokasi Saya",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section Header: Fasilitas terdekat & Lihat semua
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fasilitas terdekat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                TextButton(onClick = { /* See all facilities */ }) {
                    Text(
                        text = "Lihat semua",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = brandBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Facilities List
            when (val state = uiState) {
                is HomeUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is HomeUiState.Error -> {
                    Text(text = state.message, color = MaterialTheme.colorScheme.error)
                }
                is HomeUiState.Success -> {
                    if (state.facilities.isEmpty()) {
                        Text(
                            text = "Tidak ada fasilitas dalam radius 5 km.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textMuted
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (facility in state.facilities) {
                                FacilityCard(
                                    facility = facility,
                                    onClick = { onFacilityClick(facility) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun FacilityCard(
    facility: Facility,
    onClick: () -> Unit
) {
    val brandBlue = Color(0xFF1D63ED)
    val badgeBgBlue = Color(0xFFDCE7FC)
    val textDark = Color(0xFF1E293B)
    val textMuted = Color(0xFF64748B)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Box
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(badgeBgBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Accessible,
                    contentDescription = null,
                    tint = brandBlue,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Info Column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = facility.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = String.format(
                        Locale.getDefault(),
                        "%.0f m · %s",
                        facility.distanceKm * 1000,
                        facility.address
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = textMuted,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeBgBlue
                    ) {
                        Text(
                            text = "Akses ${facility.category.lowercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = brandBlue,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = String.format(Locale.getDefault(), "★ %.1f", facility.rating),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )
                }
            }
        }
    }
}
