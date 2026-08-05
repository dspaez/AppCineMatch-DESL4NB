package com.example.cinematch

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PeliculaViewModel(private val repository: PeliculaRepository) : ViewModel() {

    val peliculas: StateFlow<List<Pelicula>> = repository.peliculasLocales
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertarPelicula(pelicula: Pelicula){
        viewModelScope.launch {
            repository.insertarPeliculaLocal(pelicula)
        }
    }

    suspend fun obtenerPeliculaPorId(id: Int): Pelicula? {
        return repository.obtenerPeliculaLocalPorId(id)
    }

    // Estado para almacenar las películas descargadas de la API
    private val _peliculasInternet = MutableStateFlow<List<PeliculaRed>>(emptyList())
    val peliculasInternet: StateFlow<List<PeliculaRed>> = _peliculasInternet

    private val tmdbApiKey = "314b3545dc7f5ee49f8ec249415cc82e"

    fun descargarCarteleraPopular(){
        viewModelScope.launch {
            val lista = repository.obtenerCarteleraPopular(tmdbApiKey)
            if (lista.isNotEmpty()){
                _peliculasInternet.value = lista
            }
        }
    }


}

class PeliculaViewModelFactory(private val repository: PeliculaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PeliculaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PeliculaViewModel(repository) as T
        }
        throw IllegalArgumentException("Clase ViewModel desconocida")
    }
}