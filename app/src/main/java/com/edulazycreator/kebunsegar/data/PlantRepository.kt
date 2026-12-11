package com.edulazycreator.kebunsegar.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** Penyimpanan lokal sederhana (SharedPreferences + JSON). */
class PlantRepository(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("kebun_segar", Context.MODE_PRIVATE)

    fun load(): List<Plant> {
        val raw = prefs.getString(KEY, null) ?: return seed()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        Plant(
                            id = o.getLong("id"),
                            name = o.getString("name"),
                            species = o.optString("species"),
                            location = o.optString("location"),
                            intervalDays = o.optInt("intervalDays", 3),
                            lastWatered = LocalDate.parse(o.getString("lastWatered")),
                            notes = o.optString("notes"),
                        )
                    )
                }
            }
        }.getOrElse { seed() }
    }

    fun save(plants: List<Plant>) {
        val arr = JSONArray()
        plants.forEach { p ->
            arr.put(
                JSONObject()
                    .put("id", p.id)
                    .put("name", p.name)
                    .put("species", p.species)
                    .put("location", p.location)
                    .put("intervalDays", p.intervalDays)
                    .put("lastWatered", p.lastWatered.toString())
                    .put("notes", p.notes)
            )
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private fun seed(): List<Plant> {
        val today = LocalDate.now()
        return listOf(
            Plant(1, "Monstera", "Monstera deliciosa", "Teras depan", 5, today.minusDays(5), "Daun lebar, suka cahaya tidak langsung."),
            Plant(2, "Lidah Mertua", "Sansevieria", "Kamar tidur", 14, today.minusDays(9), "Tahan kering, siram saat media kering."),
            Plant(3, "Cabai Rawit", "Capsicum frutescens", "Balkon", 2, today.minusDays(3), "Butuh sinar penuh pagi."),
            Plant(4, "Sirih Gading", "Epipremnum aureum", "Ruang tamu", 4, today.minusDays(1), "Bisa merambat di rak dinding."),
            Plant(5, "Sukulen Echeveria", "Echeveria elegans", "Meja kerja", 10, today.minusDays(4), "Jangan sampai air menggenang di pot."),
        )
    }

    private companion object {
        const val KEY = "plants_json"
    }
}
