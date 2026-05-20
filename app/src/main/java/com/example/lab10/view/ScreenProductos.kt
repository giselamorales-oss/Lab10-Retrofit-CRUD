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
import com.example.lab10.data.ProductoApiService
import com.example.lab10.data.ProductoModel
import kotlinx.coroutines.launch

@Composable
fun ContenidoProductosListado(
    navController: NavHostController,
    servicio: ProductoApiService
) {
    val listaProductos: SnapshotStateList<ProductoModel> = remember { mutableStateListOf() }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            listaProductos.clear()
            val listado = servicio.selectProductos()
            listaProductos.addAll(listado)
        } catch (e: Exception) {
            error = "Error al cargar productos: ${e.message}"
            Log.e("PRODUCTOS", error)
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
                    Text("ID", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.12f))
                    Text("PRODUCTO", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.43f))
                    Text("PRECIO", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.25f))
                    Text("ACC.", fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.25f))
                }
            }

            items(listaProductos) { item ->
                Row(
                    modifier = Modifier
                        .padding(vertical = 6.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${item.id}", fontSize = 14.sp, modifier = Modifier.weight(0.12f))
                    Text(item.nombre, fontSize = 14.sp, modifier = Modifier.weight(0.43f))
                    Text(item.precio, fontSize = 14.sp, modifier = Modifier.weight(0.25f))

                    IconButton(
                        onClick = { navController.navigate("productoVer/${item.id}") },
                        modifier = Modifier.weight(0.12f)
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Editar")
                    }

                    IconButton(
                        onClick = { navController.navigate("productoDel/${item.id}") },
                        modifier = Modifier.weight(0.13f)
                    ) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Eliminar")
                    }
                }
            }
        }
    }
}

@Composable
fun ContenidoProductoEditar(
    navController: NavHostController,
    servicio: ProductoApiService,
    pid: Int = 0
) {
    val scope = rememberCoroutineScope()

    var id by remember { mutableStateOf(pid) }
    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    if (id != 0) {
        LaunchedEffect(id) {
            try {
                val objProducto = servicio.selectProducto(id.toString())

                if (objProducto.isSuccessful) {
                    nombre = objProducto.body()?.nombre ?: ""
                    precio = objProducto.body()?.precio ?: ""
                    stock = objProducto.body()?.stock?.toString() ?: ""
                    categoria = objProducto.body()?.categoria?.toString() ?: ""
                } else {
                    mensaje = "No se pudo cargar el producto"
                }

            } catch (e: Exception) {
                mensaje = "Error al cargar producto: ${e.message}"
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
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            singleLine = true
        )

        TextField(
            value = precio,
            onValueChange = { precio = it },
            label = { Text("Precio") },
            singleLine = true
        )

        TextField(
            value = stock,
            onValueChange = { stock = it },
            label = { Text("Stock") },
            singleLine = true
        )

        TextField(
            value = categoria,
            onValueChange = { categoria = it },
            label = { Text("Categoría ID") },
            singleLine = true
        )

        Button(
            modifier = Modifier.padding(top = 16.dp),
            onClick = {
                scope.launch {
                    try {
                        val objProducto = ProductoModel(
                            id = id,
                            nombre = nombre,
                            precio = precio,
                            stock = stock.toIntOrNull() ?: 0,
                            categoria = categoria.toIntOrNull() ?: 1
                        )

                        val respuesta = if (id == 0) {
                            servicio.insertProducto(objProducto)
                        } else {
                            servicio.updateProducto(id.toString(), objProducto)
                        }

                        if (respuesta.isSuccessful) {
                            navController.navigate("productos")
                        } else {
                            mensaje = "Error al guardar: ${respuesta.code()}"
                        }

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
fun ContenidoProductoEliminar(
    navController: NavHostController,
    servicio: ProductoApiService,
    id: Int
) {
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(true) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                navController.navigate("productos")
            },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Está seguro de eliminar el producto?") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                servicio.deleteProducto(id.toString())
                                navController.navigate("productos")
                            } catch (e: Exception) {
                                Log.e("PRODUCTO-DEL", "Error: ${e.message}")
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
                        navController.navigate("productos")
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}