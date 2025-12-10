package com.example.examu3

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * ViewModel: Maneja la lógica de UI y el estado de la aplicación.
 * Recibe el CharacterRepository como dependencia.
 */
class CharacterViewModel(private val repository: CharacterRepository) : ViewModel() {

    // --- ESTADO DE LA BÚSQUEDA Y LISTA PRINCIPAL (MUTABLE STATE FLOW) ---

    // Almacena la lista de personajes obtenidos de la API
    private val _characters = MutableStateFlow<List<Character>>(emptyList())
    // Expone el estado como StateFlow inmutable para ser observado por la UI
    val characters: StateFlow<List<Character>> = _characters.asStateFlow()

    // Almacena el estado de la UI (Cargando, Éxito, Error)
    private val _uiState = MutableStateFlow<UiState>(UiState.Success)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()


    // --- ESTADO DE FAVORITOS (FLOW DESDE ROOM) ---

    // Obtiene el Flow de favoritos directamente desde el repositorio (Room).
    // Esto se actualiza automáticamente cuando la base de datos cambia.
    val favorites: Flow<List<FavoriteCharacter>> = repository.getFavoriteCharacters()


    // --- FUNCIONES DE BÚSQUEDA ---

    fun searchCharacters(query: String) {
        // Ejecuta la operación de red en un scope de corrutinas del ViewModel
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                // Llama al repositorio (Retrofit)
                val response = repository.fetchCharacters(query)
                if (response.isSuccessful && response.body() != null) {
                    _characters.value = response.body()!!.results
                    _uiState.value = UiState.Success
                } else {
                    _characters.value = emptyList()
                    _uiState.value = UiState.Error("Error: ${response.code()}")
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error de conexión: ${e.message}")
            }
        }
    }


    // --- FUNCIONES DE FAVORITOS (OPERACIONES DE ROOM) ---

    /**
     * Alterna el estado de favorito de un personaje.
     * @param character El personaje de la API.
     * @param isCurrentlyFavorite El estado actual del corazón en la UI.
     */
    fun toggleFavorite(character: Character, isCurrentlyFavorite: Boolean) {
        viewModelScope.launch {
            val entity = character.toFavoriteEntity()
            if (isCurrentlyFavorite) {
                // Si es favorito, lo eliminamos (clic en la papelera en Favoritos o en el corazón lleno)
                repository.removeFavorite(entity)
            } else {
                // Si NO es favorito, lo agregamos
                repository.addFavorite(entity)
            }
            // No necesitamos actualizar la UI manualmente, el 'favorites Flow' se encarga de eso.
        }
    }

    /**
     * Función auxiliar para que la UI de detalles sepa si el corazón debe estar lleno o vacío.
     */
    fun checkIsFavorite(characterId: Int): Flow<Boolean> = flow {
        // Emite el valor actual de si el personaje es favorito o no.
        emit(repository.isFavorite(characterId))
    }
}

// --- CLASES AUXILIARES DE ESTADO Y FACTORY ---

sealed class UiState {
    object Loading : UiState()
    object Success : UiState()
    data class Error(val message: String) : UiState()
}

/**
 * Factory simple para instanciar el ViewModel con el Repository.
 * Necesario para usar viewModels en la MainActivity.
 */
class CharacterViewModelFactory(
    private val repository: CharacterRepository
) : ViewModelProvider.Factory {