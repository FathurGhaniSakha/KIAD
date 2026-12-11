package com.example.kiad.ui.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kiad.ui.auth.AuthViewModel

@Composable
fun ProfileScreen(
    viewModel: AuthViewModel = viewModel(),
    onLoggedOut: () -> Unit = {},
    onOpenAdmin: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onSavedClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()

    val brandBlue = Color(0xFF1D63ED)
    val screenBackground = Color(0xFFF5F7FA)

    var selectedBottomTab by remember { mutableIntStateOf(2) }
    var showReviewHistory by remember { mutableStateOf(false) }

    if (showReviewHistory) {
        ReviewHistoryDialog(onDismiss = { showReviewHistory = false })
    }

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
                    onClick = {
                        selectedBottomTab = 1
                        onSavedClick()
                    },
                    icon = { Icon(Icons.Default.Bookmark, contentDescription = "Tersimpan") },
                    label = { Text("Tersimpan") }
                )
                NavigationBarItem(
                    selected = selectedBottomTab == 2,
                    onClick = { selectedBottomTab = 2 },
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
        ) {
            // Blue Header Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(brandBlue)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Title
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "Profil saya",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Avatar Circle
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            tint = Color.White,
                            modifier = Modifier.size(56.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // User Name (Dynamically loaded from account)
                    Text(
                        text = currentUser?.name ?: "Dapil",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // User Email (Dynamically loaded from account)
                    Text(
                        text = currentUser?.email ?: "email@domain.com",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    if (currentUser?.role.equals("admin", ignoreCase = true)) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onOpenAdmin,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = brandBlue
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Panel Admin (CRUD & Moderasi)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // White Card Content Section
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    ProfileMenuItem(
                        icon = Icons.Default.History,
                        title = "Riwayat Ulasan",
                        subtitle = "Ulasan yang pernah Anda berikan",
                        onClick = { showReviewHistory = true }
                    )
                    ProfileMenuItem(
                        icon = Icons.Default.Settings,
                        title = "Pengaturan",
                        subtitle = "Akun dan preferensi akses",
                        onClick = {
                            Toast.makeText(context, "Fitur Pengaturan akan segera hadir", Toast.LENGTH_SHORT).show()
                        }
                    )
                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        title = "Bantuan",
                        subtitle = "Kami siap membantu",
                        onClick = {
                            Toast.makeText(context, "Fitur Bantuan akan segera hadir", Toast.LENGTH_SHORT).show()
                        }
                    )
                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        title = "Keluar",
                        subtitle = null,
                        tintColor = MaterialTheme.colorScheme.error,
                        onClick = {
                            viewModel.logout()
                            onLoggedOut()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    tintColor: Color = Color(0xFF1D63ED),
    onClick: () -> Unit
) {
    val textDark = Color(0xFF1E293B)
    val textMuted = Color(0xFF64748B)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tintColor,
            modifier = Modifier.size(24.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (tintColor == Color(0xFF1D63ED)) textDark else tintColor
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = textMuted
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Detail",
            tint = textMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}
