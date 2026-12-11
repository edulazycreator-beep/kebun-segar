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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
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
import com.edulazycreator.kebunsegar.data.Plant
import com.edulazycreator.kebunsegar.data.PlantFilter
import com.edulazycreator.kebunsegar.ui.components.BrandCard
import com.edulazycreator.kebunsegar.ui.components.BrandChip
import com.edulazycreator.kebunsegar.ui.components.EmptyState
import com.edulazycreator.kebunsegar.ui.components.PlantRow
import com.edulazycreator.kebunsegar.ui.components.SectionHeader
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    vm: KebunViewModel,
    onOpenPlant: (Long) -> Unit,
    onAdd: () -> Unit,
) {
    val plants by vm.plants.collectAsState()
    val filter by vm.filter.collectAsState()

    val visible = when (filter) {
        PlantFilter.SEMUA -> plants
        PlantFilter.PERLU_DISIRAM -> plants.filter { it.isDue }
        PlantFilter.TERLAMBAT -> plants.filter { it.daysUntilWater < 0 }
    }.sortedBy { it.daysUntilWater }

    val dueCount = plants.count { it.isDue }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item {
            Text(
                text = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id"))),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Kebun Segar",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (dueCount == 0) "Semua tanaman sudah disiram. Mantap!" else "$dueCount tanaman menunggu disiram hari ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Total", plants.size.toString(), R.drawable.ic_sprout, Modifier.weight(1f))
                StatCard("Perlu disiram", dueCount.toString(), R.drawable.ic_droplets, Modifier.weight(1f))
                StatCard("Terlambat", plants.count { it.daysUntilWater < 0 }.toString(), R.drawable.ic_clock, Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
        }

        item {
            SectionHeader("Tanaman saya")
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlantFilter.entries.forEach { f ->
                    BrandChip(text = f.label, selected = filter == f, onClick = { vm.setFilter(f) })
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        if (visible.isEmpty()) {
            item {
                EmptyState(
                    title = if (plants.isEmpty()) "Belum ada tanaman" else "Tidak ada di filter ini",
                    message = if (plants.isEmpty()) "Tambahkan tanaman pertama dan mulai atur jadwal siramnya." else "Coba pilih filter lain untuk melihat tanamanmu.",
                    icon = painterResource(R.drawable.ic_leaf),
                )
            }
        } else {
            items(visible, key = { it.id }) { plant ->
                PlantRow(
                    plant = plant,
                    onClick = { onOpenPlant(plant.id) },
                    onWater = { vm.water(plant.id) },
                )
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            BrandCard(container = MaterialTheme.colorScheme.surfaceVariant) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painterResource(R.drawable.ic_info),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Tips: siram pagi hari agar air terserap sebelum matahari terik.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, icon: Int, modifier: Modifier = Modifier) {
    BrandCard(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
        }
    }
}
