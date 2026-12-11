package com.example.kiad.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kiad.data.model.Facility

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacilityFormDialog(
    initialFacility: Facility? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, address: String, lat: Double, lon: Double) -> Unit
) {
    val categories = listOf("Ramp", "Toilet Difabel", "Lift", "Guiding Block")

    var name by remember { mutableStateOf(initialFacility?.name ?: "") }
    var category by remember { mutableStateOf(initialFacility?.category ?: categories.first()) }
    var address by remember { mutableStateOf(initialFacility?.address ?: "") }
    var latText by remember { mutableStateOf(initialFacility?.latitude?.toString() ?: "-7.9542") }
    var lonText by remember { mutableStateOf(initialFacility?.longitude?.toString() ?: "112.6143") }
    var expanded by remember { mutableStateOf(false) }

    val latValue = latText.toDoubleOrNull()
    val lonValue = lonText.toDoubleOrNull()
    val isValid = name.isNotBlank() && address.isNotBlank() && latValue != null && lonValue != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialFacility == null) "Tambah Fasilitas" else "Edit Fasilitas")
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Fasilitas") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori Aksesibilitas") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = latText,
                        onValueChange = { latText = it },
                        label = { Text("Latitude") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lonText,
                        onValueChange = { lonText = it },
                        label = { Text("Longitude") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (latValue != null && lonValue != null) {
                        onSave(name, category, address, latValue, lonValue)
                    }
                },
                enabled = isValid
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
