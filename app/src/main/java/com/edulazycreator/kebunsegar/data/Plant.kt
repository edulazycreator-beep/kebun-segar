package com.edulazycreator.kebunsegar.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Satu tanaman di kebun. */
data class Plant(
    val id: Long,
    val name: String,
    val species: String,
    val location: String,
    val intervalDays: Int,
    val lastWatered: LocalDate,
    val notes: String = "",
) {
    val nextWater: LocalDate get() = lastWatered.plusDays(intervalDays.toLong())

    /** Positif = belum jatuh tempo, 0 = hari ini, negatif = terlambat. */
    val daysUntilWater: Long get() = ChronoUnit.DAYS.between(LocalDate.now(), nextWater)

    val isDue: Boolean get() = daysUntilWater <= 0

    val statusLabel: String
        get() = when {
            daysUntilWater < 0 -> "Terlambat ${-daysUntilWater} hari"
            daysUntilWater == 0L -> "Siram hari ini"
            daysUntilWater == 1L -> "Besok"
            else -> "$daysUntilWater hari lagi"
        }

    /** 0f..1f — seberapa segar (1 = baru disiram). */
    val freshness: Float
        get() {
            if (intervalDays <= 0) return 1f
            val elapsed = ChronoUnit.DAYS.between(lastWatered, LocalDate.now()).toFloat()
            return (1f - elapsed / intervalDays).coerceIn(0f, 1f)
        }
}

enum class PlantFilter(val label: String) {
    SEMUA("Semua"),
    PERLU_DISIRAM("Perlu disiram"),
    TERLAMBAT("Terlambat"),
}
