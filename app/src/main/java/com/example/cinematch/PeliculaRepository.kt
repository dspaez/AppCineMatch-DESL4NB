package com.example.cinematch

import kotlinx.coroutines.flow.Flow

// El repositorio pide el DAO (Room) y el API (Retrofit) en su constructor
class PeliculaRepository(
    private val peliculaDao: PeliculaDao,
    private val tmdbApi: TmdbApi
) {

    // --- 1. OPERACIONES LOCALES (ROOM) ---

    // Obtenemos el Flow de la base de datos
    val peliculasLocales: Flow<List<Pelicula>> = peliculaDao.obtenerPeliculas()

    suspend fun insertarPeliculaLocal(pelicula: Pelicula) {
        peliculaDao.insertarPelicula(pelicula)
    }

    suspend fun obtenerPeliculaLocalPorId(id: Int): Pelicula? {
        return peliculaDao.obtenerPeliculaPorId(id)
    }

    // --- 2. OPERACIONES DE RED (RETROFIT) ---

    suspend fun obtenerCarteleraPopular(apiKey: String): List<PeliculaRed> {
        return try {
            val respuesta = tmdbApi.obtenerPeliculasPopulares(apiKey)
            respuesta.resultados
        } catch (e: Exception) {
            android.util.Log.e("CineMatch", "Error en Repositorio: ${e.message}")
            emptyList() // Si hay error de internet, devolvemos una lista vacía para que no explote la app
        }
    }
}

