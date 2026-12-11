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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.edulazycreator.kebunsegar.R
import com.edulazycreator.kebunsegar.ui.components.BrandCard
import com.edulazycreator.kebunsegar.ui.components.EmptyState
import com.edulazycreator.kebunsegar.ui.components.GhostButton
import com.edulazycreator.kebunsegar.ui.components.PrimaryButton
import com.edulazycreator.kebunsegar.ui.components.StatusPill
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DetailScreen(
    vm: KebunViewModel,
    plantId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
) {
    val plants by vm.plants.collectAsState()
    val plant = plants.firstOrNull { it.id == plantId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        if (plant == null) {
            EmptyState(
                title = "Tanaman tidak ditemukan",
                message = "Data mungkin sudah dihapus. Kembali ke daftar tanaman.",
                icon = painterResource(R.drawable.ic_leaf),
            )
            GhostButton("Kembali", onBack, Modifier.fillMaxWidth(), painterResource(R.drawable.ic_arrow_left))
            return@Column
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(onClick = onBack, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_arrow_left), "Kembali", modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Text("Detail tanaman", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(20.dp))

        BrandCard {
            Column(modifier = Modifier.padding(20.dp)) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_sprout),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(plant.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    plant.species.ifBlank { "Spesies belum diisi" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                StatusPill(plant)
            }
        }

        Spacer(Modifier.height(12.dp))

        BrandCard {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Tingkat kesegaran", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { plant.freshness },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "${(plant.freshness * 100).toInt()}% — ${if (plant.freshness > 0.5f) "masih segar" else "segera disiram"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        BrandCard {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                InfoRow(R.drawable.ic_map_pin, "Lokasi", plant.location.ifBlank { "-" })
                InfoRow(R.drawable.ic_clock, "Interval siram", "Tiap ${plant.intervalDays} hari")
                InfoRow(
                    R.drawable.ic_droplet,
                    "Terakhir disiram",
                    plant.lastWatered.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("id"))),
                )
                InfoRow(
                    R.drawable.ic_calendar_days,
                    "Jadwal berikutnya",
                    plant.nextWater.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("id"))),
                )
            }
        }

        if (plant.notes.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            BrandCard(container = MaterialTheme.colorScheme.surfaceVariant) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painterResource(R.drawable.ic_notebook_pen),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Catatan", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(plant.notes, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        PrimaryButton(
            text = "Tandai sudah disiram",
            onClick = { vm.water(plant.id) },
            modifier = Modifier.fillMaxWidth(),
            icon = painterResource(R.drawable.ic_check_check),
        )
        Spacer(Modifier.height(10.dp))
        GhostButton(
            text = "Ubah data",
            onClick = { onEdit(plant.id) },
            modifier = Modifier.fillMaxWidth(),
            icon = painterResource(R.drawable.ic_pencil),
        )
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun InfoRow(icon: Int, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}
