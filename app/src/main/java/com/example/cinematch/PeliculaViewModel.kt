package com.example.cinematch

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PeliculaViewModel(private val dao: PeliculaDao) : ViewModel() {

    val peliculas: StateFlow<List<Pelicula>> = dao.obtenerPeliculas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertarPelicula(pelicula: Pelicula){
        viewModelScope.launch {
            dao.insertarPelicula(pelicula)
        }
    }

    suspend fun obtenerPeliculaPorId(id: Int): Pelicula? {
        return dao.obtenerPeliculaPorId(id)
    }
}

class PeliculaViewModelFactory(private val dao: PeliculaDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PeliculaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PeliculaViewModel(dao) as T
        }
        throw IllegalArgumentException("Clase ViewModel desconocida")
    }
}