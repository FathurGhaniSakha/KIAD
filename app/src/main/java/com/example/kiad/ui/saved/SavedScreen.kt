package com.example.kiad.ui.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kiad.data.model.Facility
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.Locale

@Composable
private fun SavedEmptyState(
    title: String,
    message: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Bookmark,
            contentDescription = null,
            tint = Color(0xFF94A3B8),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF64748B),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onAction) { Text(actionLabel) }
    }
}

@Composable
fun SavedScreen(
    viewModel: SavedViewModel = viewModel(),
    onFacilityClick: (Facility) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val screenBackground = Color(0xFFF5F7FA)
    val brandBlue = Color(0xFF1D63ED)
    val badgeBgBlue = Color(0xFFDCE7FC)
    val textDark = Color(0xFF1E293B)
    val textMuted = Color(0xFF64748B)

    var selectedBottomTab by remember { mutableIntStateOf(1) }

    val uiState by viewModel.uiState.collectAsState()
    val savedFacilities = (uiState as? SavedUiState.Success)?.facilities.orEmpty()

    LaunchedEffect(Unit) { viewModel.loadSaved() }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedBottomTab == 0,
                    onClick = {
                        selectedBottomTab = 0
                        onHomeClick()
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                    label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = selectedBottomTab == 1,
                    onClick = { selectedBottomTab = 1 },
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
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Title "Tersimpan"
            Text(
                text = "Tersimpan",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = textDark
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Header Row: "Tempat pilihanmu" & Badge count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tempat pilihanmu",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeBgBlue
                ) {
                    Text(
                        text = "${savedFacilities.size} tempat",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = brandBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Temukan kembali tujuan favoritmu.",
                style = MaterialTheme.typography.bodyMedium,
                color = textMuted
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Saved Facility Cards List
            when (val state = uiState) {
                is SavedUiState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = brandBlue) }

                is SavedUiState.NotLoggedIn -> SavedEmptyState(
                    title = "Masuk terlebih dahulu",
                    message = "Login untuk menyimpan fasilitas favorit dan melihatnya di sini.",
                    actionLabel = "Masuk",
                    onAction = onProfileClick
                )

                is SavedUiState.Error -> SavedEmptyState(
                    title = "Gagal memuat",
                    message = state.message,
                    actionLabel = "Coba lagi",
                    onAction = { viewModel.loadSaved() }
                )

                is SavedUiState.Success -> if (savedFacilities.isEmpty()) {
                    SavedEmptyState(
                        title = "Belum ada tempat tersimpan",
                        message = "Tekan ikon bookmark di halaman detail fasilitas untuk menyimpannya.",
                        actionLabel = "Jelajahi fasilitas",
                        onAction = onHomeClick
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(savedFacilities, key = { it.id }) { facility ->
                            SavedFacilityCard(
                                facility = facility,
                                onClick = { onFacilityClick(facility) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedFacilityCard(
    facility: Facility,
    onClick: () -> Unit
) {
    val brandBlue = Color(0xFF1D63ED)
    val textDark = Color(0xFF1E293B)
    val textMuted = Color(0xFF64748B)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail Image Box
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brandBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = null,
                    tint = brandBlue.copy(alpha = 0.7f),
                    modifier = Modifier.size(32.dp)
                )
            }

            // Info Column
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = facility.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (facility.distanceKm < 1) {
                            String.format(Locale.getDefault(), "%.0f m", facility.distanceKm * 1000)
                        } else {
                            String.format(Locale.getDefault(), "%.1f km", facility.distanceKm)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = textMuted
                    )
                    Text(text = "·", color = textMuted)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFB800),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f", facility.rating),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                    }
                }
            }

            // Bookmark Ribbon Icon on Right
            Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = "Tersimpan",
                tint = brandBlue,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
