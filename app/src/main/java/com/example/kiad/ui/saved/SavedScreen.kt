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
import java.util.Locale

@Composable
fun SavedScreen(
    savedFacilities: List<Facility> = listOf(
        Facility(
            id = "s1",
            name = "Stasiun Gambir",
            category = "Transportasi",
            address = "Gambir, Jakarta Pusat",
            latitude = -6.1767,
            longitude = 106.8306,
            distanceKm = 2.1,
            rating = 4.5,
            totalReviews = 150
        ),
        Facility(
            id = "s2",
            name = "Taman Suropati",
            category = "Fasilitas Umum",
            address = "Menteng, Jakarta Pusat",
            latitude = -6.1950,
            longitude = 106.8350,
            distanceKm = 3.4,
            rating = 4.7,
            totalReviews = 98
        ),
        Facility(
            id = "s3",
            name = "Perpustakaan Nasional",
            category = "Pendidikan",
            address = "Jl. Medan Merdeka Sel.",
            latitude = -6.1754,
            longitude = 106.8272,
            distanceKm = 0.45,
            rating = 4.8,
            totalReviews = 230
        )
    ),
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
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(savedFacilities) { facility ->
                    SavedFacilityCard(
                        facility = facility,
                        onClick = { onFacilityClick(facility) }
                    )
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
