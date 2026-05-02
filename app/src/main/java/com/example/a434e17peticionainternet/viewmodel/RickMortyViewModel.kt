package com.example.a434e17peticionainternet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a434e17peticionainternet.data.CharacterDto
import com.example.a434e17peticionainternet.data.EpisodeDto
import com.example.a434e17peticionainternet.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RickMortyUiState(
    val isLoading: Boolean = false,
    val characters: List<CharacterDto> = emptyList(),
    val errorMessage: String? = null,
    val selectedCharacter: CharacterDto? = null,
    val episodes: List<EpisodeDto> = emptyList(),
    val isLoadingEpisodes: Boolean = false
)

class RickMortyViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RickMortyUiState())
    val uiState: StateFlow<RickMortyUiState> = _uiState.asStateFlow()

    init {
        buscarPersonajes()
    }

    fun buscarPersonajes(
        nombre: String = "",
        estado: String = "",
        genero: String = "",
        especie: String = ""
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                selectedCharacter = null,
                episodes = emptyList()
            )

            try {
                val response = RetrofitInstance.api.getCharacters(
                    name = nombre.ifBlank { null },
                    status = estado.ifBlank { null },
                    gender = genero.ifBlank { null },
                    species = especie.ifBlank { null }
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    characters = response.results,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    characters = emptyList(),
                    errorMessage = "No se encontraron personajes con esos filtros."
                )
            }
        }
    }

    fun cargarTodos() {
        buscarPersonajes()
    }

    fun verDetalles(character: CharacterDto) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                selectedCharacter = character,
                episodes = emptyList(),
                isLoadingEpisodes = true
            )

            try {
                val ids = character.episode
                    .mapNotNull { url -> url.substringAfterLast("/").toIntOrNull() }
                    .take(8)

                val episodios = ids.map { id ->
                    RetrofitInstance.api.getEpisodeById(id)
                }

                _uiState.value = _uiState.value.copy(
                    episodes = episodios,
                    isLoadingEpisodes = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    episodes = emptyList(),
                    isLoadingEpisodes = false
                )
            }
        }
    }

    fun cerrarDetalles() {
        _uiState.value = _uiState.value.copy(
            selectedCharacter = null,
            episodes = emptyList(),
            isLoadingEpisodes = false
        )
    }
}