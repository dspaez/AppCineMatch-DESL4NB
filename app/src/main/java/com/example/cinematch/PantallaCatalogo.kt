package com.example.cinematch

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCatalogo(navController: NavController, viewModel: PeliculaViewModel) {

    // Observamos la lista de películas desde el ViewModel
    val listaPeliculas by viewModel.peliculas.collectAsState()

    // Obtenemos el contexto actual para poder usarlo en AjustesUsuario
    val context = LocalContext.current
    // Obtenemos el nombre de usuario desde AjustesUsuario
    val ajustesUsuario = remember { AjustesUsuario(context) }
    // Observamos el flujo de nombre de usuario y lo convertimos en un estado para que Compose lo observe
    val nombreUsuario by ajustesUsuario.nombreUsuarioFlow.collectAsState(initial = "Cargando...")

    // SCAFFOLD nos da una estructura profesional con Barra Superior
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Hola $nombreUsuario", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {

                    IconButton(onClick = { navController.navigate("cartelera") }) {
                        Icon(Icons.Default.Movie, contentDescription = "Cartelera")
                    }

                    IconButton(onClick = { navController.navigate("ajustes") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                    }
                }
            )
        },

        //Agregar un boton para insertar datos
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    //Insertar una pelicula de ejemplo
                    val nuevaPelicula = Pelicula(
                        titulo = "Spider-Man",
                        director = "Sam Raimi",
                        anio = 2002,
                        sinopsis = "Un joven estudiante de secundaria adquiere poderes arácnidos y lucha contra el crimen en Nueva York.",
                        calificacion = 8.2,
                        urlImagen = "https://www.themoviedb.org/t/p/w600_and_h900_face/bCDaKZLRkrVVtPNyHxUfKvepW1N.jpg"

                    )
                    viewModel.insertarPelicula(nuevaPelicula)
                }
            )
            {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar Película")
            }
        }

    ) { paddingValues -> // Padding automático para no tapar la barra

        //Mensaje si la base de datos esta vacia
        if (listaPeliculas.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No hay películas en el catálogo. Agrega una usando el botón +",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) } // Espacio inicial
                items(listaPeliculas) { pelicula ->
                    ItemPelicula(pelicula = pelicula, navController = navController)
                }
            }
        }
    }
}

@Composable
fun ItemPelicula(pelicula: Pelicula, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clickable { navController.navigate("detalles/${pelicula.id}") },
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = pelicula.urlImagen,
                contentDescription = "Póster de ${pelicula.titulo}",
                modifier = Modifier
                    .width(110.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)),
                contentScale = ContentScale.Crop,
                // Agregamos un log de error aquí también para depurar el catálogo
                onError = { state ->
                    android.util.Log.e("CineMatch", "Error cargando catálogo: ${state.result.throwable.message}")
                }
            )

            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = pelicula.titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = pelicula.director, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "⭐ ${pelicula.calificacion}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
