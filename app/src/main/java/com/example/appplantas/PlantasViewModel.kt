package com.example.appplantas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PlantasUiState(
    val plantas: List<Planta> = emptyList(),
    val plantasAleatorias: List<Planta> = emptyList(),
    val plantasFiltradas: List<Planta> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val favoritos: Set<String> = emptySet()
)

class PlantasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PlantasUiState())
    val uiState: StateFlow<PlantasUiState> = _uiState.asStateFlow()

    fun cargarPlantas() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val plantas = withContext(Dispatchers.IO) {
                    PlantasRemoteDataSource.fetchPlantas()
                }
                val aleatorias = plantas.shuffled().take(3)
                _uiState.value = _uiState.value.copy(
                    plantas = plantas,
                    plantasAleatorias = aleatorias,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error al cargar plantas: ${e.message}"
                )
            }
        }
    }

    fun buscarPlantas(query: String) {
        val filtered = if (query.isEmpty()) {
            _uiState.value.plantas
        } else {
            _uiState.value.plantas.filter { planta ->
                planta.nombreComun?.contains(query, ignoreCase = true) == true ||
                        planta.nombreCientifico?.contains(query, ignoreCase = true) == true ||
                        planta.familia?.contains(query, ignoreCase = true) == true
            }
        }
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            plantasFiltradas = filtered
        )
    }

    fun actualizarFavoritos(favoritos: Set<String>) {
        _uiState.value = _uiState.value.copy(favoritos = favoritos)
    }

    fun obtenerPlantasFavoritas(): List<Planta> {
        val favoritos = _uiState.value.favoritos
        return _uiState.value.plantas.filter { favoritos.contains(it.nombreComun) }
    }
}