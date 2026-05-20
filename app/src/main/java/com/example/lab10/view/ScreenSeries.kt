package com.example.lab10.view

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.lab10.data.SerieApiService
import com.example.lab10.data.SerieModel
import kotlinx.coroutines.launch

@Composable
fun ContenidoSeriesListado(
    navController: NavHostController,
    servicio: SerieApiService
) {
    val listaSeries: SnapshotStateList<SerieModel> = remember { mutableStateListOf() }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            listaSeries.clear()
            val listado = servicio.selectSeries()
            listaSeries.addAll(listado)
        } catch (e: Exception) {
            error = "Error al cargar datos: ${e.message}"
            Log.e("SERIES", error)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        if (error.isNotEmpty()) {
            Text(text = error)
        }

        LazyColumn {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ID",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.15f)
                    )

                    Text(
                        text = "SERIE",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.50f)
                    )

                    Text(
                        text = "RATING",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.20f)
                    )

                    Text(
                        text = "ACCIÓN",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(0.30f)
                    )
                }
            }

            items(listaSeries) { item ->
                Row(
                    modifier = Modifier
                        .padding(vertical = 6.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${item.id}",
                        fontSize = 15.sp,
                        modifier = Modifier.weight(0.15f)
                    )

                    Text(
                        text = item.name,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(0.50f)
                    )

                    Text(
                        text = "${item.rating}",
                        fontSize = 15.sp,
                        modifier = Modifier.weight(0.20f)
                    )

                    IconButton(
                        onClick = {
                            navController.navigate("serieVer/${item.id}")
                        },
                        modifier = Modifier.weight(0.15f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Editar"
                        )
                    }

                    IconButton(
                        onClick = {
                            navController.navigate("serieDel/${item.id}")
                        },
                        modifier = Modifier.weight(0.15f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Eliminar"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContenidoSerieEditar(
    navController: NavHostController,
    servicio: SerieApiService,
    pid: Int = 0
) {
    val scope = rememberCoroutineScope()

    var id by remember { mutableStateOf(pid) }
    var name by remember { mutableStateOf("") }
    var releaseDate by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    if (id != 0) {
        LaunchedEffect(id) {
            try {
                val objSerie = servicio.selectSerie(id.toString())

                if (objSerie.isSuccessful) {
                    name = objSerie.body()?.name ?: ""
                    releaseDate = objSerie.body()?.release_date ?: ""
                    rating = objSerie.body()?.rating?.toString() ?: ""
                    category = objSerie.body()?.category ?: ""
                } else {
                    mensaje = "No se pudo cargar la serie"
                }

            } catch (e: Exception) {
                mensaje = "Error al cargar serie: ${e.message}"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextField(
            value = id.toString(),
            onValueChange = {},
            label = { Text("ID") },
            readOnly = true,
            singleLine = true
        )

        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre") },
            singleLine = true
        )

        TextField(
            value = releaseDate,
            onValueChange = { releaseDate = it },
            label = { Text("Fecha de estreno") },
            singleLine = true
        )

        TextField(
            value = rating,
            onValueChange = { rating = it },
            label = { Text("Rating") },
            singleLine = true
        )

        TextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Categoría") },
            singleLine = true
        )

        Button(
            modifier = Modifier.padding(top = 16.dp),
            onClick = {
                scope.launch {
                    try {
                        val ratingNumero = rating.toIntOrNull() ?: 0

                        val objSerie = SerieModel(
                            id = id,
                            name = name,
                            release_date = releaseDate,
                            rating = ratingNumero,
                            category = category
                        )

                        if (id == 0) {
                            servicio.insertSerie(objSerie)
                        } else {
                            servicio.updateSerie(id.toString(), objSerie)
                        }

                        navController.navigate("series")

                    } catch (e: Exception) {
                        mensaje = "Error al guardar: ${e.message}"
                    }
                }
            }
        ) {
            Text("Grabar")
        }

        if (mensaje.isNotEmpty()) {
            Text(
                text = mensaje,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
fun ContenidoSerieEliminar(
    navController: NavHostController,
    servicio: SerieApiService,
    id: Int
) {
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(true) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                navController.navigate("series")
            },
            title = {
                Text(text = "Confirmar eliminación")
            },
            text = {
                Text("¿Está seguro de eliminar la serie?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                servicio.deleteSerie(id.toString())
                                navController.navigate("series")
                            } catch (e: Exception) {
                                Log.e("SERIE-DEL", "Error: ${e.message}")
                            }
                        }
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        showDialog = false
                        navController.navigate("series")
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}