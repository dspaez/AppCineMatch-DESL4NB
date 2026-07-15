package com.example.cinematch

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PeliculaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPelicula(pelicula: Pelicula)

    @Query("SELECT * FROM peliculas")
    fun obtenerPeliculas(): Flow<List<Pelicula>>

    @Query("SELECT * FROM peliculas WHERE id = :idBuscado")
    suspend fun obtenerPeliculaPorId(idBuscado: Int): Pelicula?

    @Query("DELETE FROM peliculas")
    suspend fun borrarTodas()
}