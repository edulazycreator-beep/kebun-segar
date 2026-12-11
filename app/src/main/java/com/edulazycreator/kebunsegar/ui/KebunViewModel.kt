package com.edulazycreator.kebunsegar.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.edulazycreator.kebunsegar.data.Plant
import com.edulazycreator.kebunsegar.data.PlantFilter
import com.edulazycreator.kebunsegar.data.PlantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

class KebunViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = PlantRepository(app)

    private val _plants = MutableStateFlow(repo.load())
    val plants: StateFlow<List<Plant>> = _plants.asStateFlow()

    private val _filter = MutableStateFlow(PlantFilter.SEMUA)
    val filter: StateFlow<PlantFilter> = _filter.asStateFlow()

    fun setFilter(f: PlantFilter) { _filter.value = f }

    fun plantById(id: Long): Plant? = _plants.value.firstOrNull { it.id == id }

    fun water(id: Long) = update(id) { it.copy(lastWatered = LocalDate.now()) }

    fun delete(id: Long) {
        _plants.update { list -> list.filterNot { it.id == id } }
        persist()
    }

    fun upsert(
        id: Long?,
        name: String,
        species: String,
        location: String,
        intervalDays: Int,
        notes: String,
    ) {
        if (id == null) {
            val newId = (_plants.value.maxOfOrNull { it.id } ?: 0L) + 1L
            _plants.update {
                it + Plant(
                    id = newId,
                    name = name.trim(),
                    species = species.trim(),
                    location = location.trim(),
                    intervalDays = intervalDays.coerceIn(1, 60),
                    lastWatered = LocalDate.now(),
                    notes = notes.trim(),
                )
            }
        } else {
            _plants.update { list ->
                list.map {
                    if (it.id == id) it.copy(
                        name = name.trim(),
                        species = species.trim(),
                        location = location.trim(),
                        intervalDays = intervalDays.coerceIn(1, 60),
                        notes = notes.trim(),
                    ) else it
                }
            }
        }
        persist()
    }

    private fun update(id: Long, block: (Plant) -> Plant) {
        _plants.update { list -> list.map { if (it.id == id) block(it) else it } }
        persist()
    }

    private fun persist() = repo.save(_plants.value)
}
