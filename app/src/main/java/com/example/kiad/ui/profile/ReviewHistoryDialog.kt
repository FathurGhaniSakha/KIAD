package com.example.kiad.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kiad.data.model.Review
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReviewHistoryDialog(
    onDismiss: () -> Unit,
    viewModel: ReviewHistoryViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.load() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Riwayat Ulasan Saya") },
        text = {
            Box(modifier = Modifier.heightIn(min = 120.dp, max = 420.dp)) {
                when (val s = state) {
                    is ReviewHistoryState.Loading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                    is ReviewHistoryState.Error -> Text(s.message)
                    is ReviewHistoryState.Success -> if (s.reviews.isEmpty()) {
                        Text("Anda belum pernah memberikan ulasan.")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(s.reviews, key = { it.id }) { review -> ReviewHistoryItem(review) }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

@Composable
private fun ReviewHistoryItem(review: Review) {
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy", Locale("id", "ID")) }
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F7FA))) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Text(
                text = review.facilityName.ifBlank { "Fasilitas" },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(5) { i ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (i < review.rating.toInt()) Color(0xFFFFB800) else Color(0xFFCBD5E1),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = dateFormat.format(Date(review.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(review.comment, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
