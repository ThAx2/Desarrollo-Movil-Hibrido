package com.example.rickmorty.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickmorty.data.Character
import com.example.rickmorty.data.CharacterRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class UiState(
    val characters: List<Character> = emptyList(),
    val query: String = "",
    val page: Int = 0,
    val hasNext: Boolean = true,
    val loading: Boolean = false,
    val error: String? = null,
    val resetId: Int = 0   // cambia con cada búsqueda nueva, para volver al inicio de la lista
)

@OptIn(FlowPreview::class)
class CharactersViewModel(
    private val repository: CharacterRepository = CharacterRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")
    private var job: Job? = null

    init {
        load(reset = true)
        // Flow: espera 400 ms sin cambios antes de buscar, para no llamar a la API en cada letra.
        viewModelScope.launch {
            queryFlow
                .drop(1)
                .debounce(400)
                .distinctUntilChanged()
                .collect { load(reset = true) }
        }
    }

    fun onQueryChange(text: String) {
        _state.update { it.copy(query = text) }
        queryFlow.value = text
    }

    fun loadNextPage() {
        val s = _state.value
        if (s.loading || !s.hasNext || s.error != null || s.characters.isEmpty()) return
        load(reset = false)
    }

    fun retry() = load(reset = _state.value.characters.isEmpty())

    private fun load(reset: Boolean) {
        job?.cancel()
        job = viewModelScope.launch {
            val current = _state.value
            val page = if (reset) 1 else current.page + 1
            _state.update { it.copy(loading = true, error = null) }
            try {
                val result = repository.getPage(page, current.query)
                _state.update {
                    it.copy(
                        characters = if (reset) result.characters else it.characters + result.characters,
                        page = page,
                        hasNext = result.hasNext,
                        loading = false,
                        resetId = if (reset) it.resetId + 1 else it.resetId
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        characters = if (reset) emptyList() else it.characters,
                        loading = false,
                        error = e.toUserMessage()
                    )
                }
            }
        }
    }

    private fun Exception.toUserMessage(): String = when (this) {
        is IOException -> "Sin conexión o el servidor no responde. Revisa tu internet."
        is HttpException -> "Error del servidor (código ${code()})."
        else -> "Ocurrió un error inesperado."
    }
}
