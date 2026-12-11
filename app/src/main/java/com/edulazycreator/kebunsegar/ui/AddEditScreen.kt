package com.edulazycreator.kebunsegar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.edulazycreator.kebunsegar.R
import com.edulazycreator.kebunsegar.ui.components.BrandCard
import com.edulazycreator.kebunsegar.ui.components.GhostButton
import com.edulazycreator.kebunsegar.ui.components.PrimaryButton

@Composable
fun AddEditScreen(
    vm: KebunViewModel,
    plantId: Long?,
    onDone: () -> Unit,
) {
    val plants by vm.plants.collectAsState()
    val existing = plantId?.let { id -> plants.firstOrNull { it.id == id } }

    var name by remember(plantId) { mutableStateOf(existing?.name ?: "") }
    var species by remember(plantId) { mutableStateOf(existing?.species ?: "") }
    var location by remember(plantId) { mutableStateOf(existing?.location ?: "") }
    var interval by remember(plantId) { mutableStateOf((existing?.intervalDays ?: 3).toString()) }
    var notes by remember(plantId) { mutableStateOf(existing?.notes ?: "") }
    var showDelete by remember { mutableStateOf(false) }

    val intervalValue = interval.toIntOrNull() ?: 0
    val valid = name.isNotBlank() && intervalValue in 1..60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(onClick = onDone, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_x), "Tutup", modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                if (existing == null) "Tambah tanaman" else "Ubah tanaman",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(Modifier.height(20.dp))

        BrandCard {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BrandField("Nama tanaman *", name, { name = it }, "mis. Monstera")
                BrandField("Spesies", species, { species = it }, "mis. Monstera deliciosa")
                BrandField("Lokasi", location, { location = it }, "mis. Teras depan")
                BrandField(
                    "Interval siram (hari) *",
                    interval,
                    { input -> interval = input.filter { it.isDigit() }.take(2) },
                    "1 - 60",
                    KeyboardType.Number,
                )
                BrandField("Catatan", notes, { notes = it }, "Tips perawatan singkat", singleLine = false)
            }
        }

        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = if (existing == null) "Simpan tanaman" else "Simpan perubahan",
            onClick = {
                vm.upsert(plantId, name, species, location, intervalValue, notes)
                onDone()
            },
            modifier = Modifier.fillMaxWidth(),
            icon = painterResource(R.drawable.ic_check),
            enabled = valid,
        )

        if (existing != null) {
            Spacer(Modifier.height(10.dp))
            GhostButton(
                text = "Hapus tanaman",
                onClick = { showDelete = true },
                modifier = Modifier.fillMaxWidth(),
                icon = painterResource(R.drawable.ic_trash_2),
            )
        }
        Spacer(Modifier.height(28.dp))
    }

    if (showDelete && plantId != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Hapus tanaman?") },
            text = { Text("\"${existing?.name ?: ""}\" akan dihapus dari kebun dan jadwal siramnya.") },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    vm.delete(plantId)
                    onDone()
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Batal") }
            },
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

@Composable
private fun BrandField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            shape = MaterialTheme.shapes.small,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = MaterialTheme.typography.bodyLarge,
        )
    }
}
