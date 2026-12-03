package com.bosch.finanzas.ui.categorias

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bosch.finanzas.data.remote.CategoriaResponse
import com.bosch.finanzas.data.remote.TipoCategoria

@Composable
fun CategoriasScreen(
    modifier: Modifier = Modifier,
    viewModel: CategoriasViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val formulario by viewModel.formulario.collectAsState()
    val borrado by viewModel.borrado.collectAsState()

    // Se ejecuta cada vez que la pantalla entra en composición: la lista siempre está al día.
    LaunchedEffect(Unit) {
        viewModel.cargar(conIndicador = false)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("Categorías", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            when (val s = estado) {
                CategoriasUiState.Cargando -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }

                is CategoriasUiState.Error -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(s.mensaje)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.cargar() }) { Text("Reintentar") }
                }

                is CategoriasUiState.Exito -> if (s.categorias.isEmpty()) {
                    Text("No tienes categorías. Pulsa + para crear la primera.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        // Espacio al final para que el botón + no tape la última categoría.
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        seccion(
                            titulo = "Gastos",
                            categorias = s.categorias.filter { it.tipo == TipoCategoria.GASTO },
                            onEditar = viewModel::editarCategoria,
                            onBorrar = viewModel::pedirBorrado
                        )
                        seccion(
                            titulo = "Ingresos",
                            categorias = s.categorias.filter { it.tipo == TipoCategoria.INGRESO },
                            onEditar = viewModel::editarCategoria,
                            onBorrar = viewModel::pedirBorrado
                        )
                    }
                }
            }
        }

        if (estado is CategoriasUiState.Exito) {
            FloatingActionButton(
                onClick = { viewModel.nuevaCategoria() },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva categoría")
            }
        }
    }

    formulario?.let { f ->
        CategoriaFormDialog(
            estado = f,
            onNombreCambia = viewModel::alCambiarNombre,
            onTipoCambia = viewModel::alCambiarTipo,
            onGuardar = viewModel::guardar,
            onCancelar = viewModel::cerrarFormulario
        )
    }

    borrado?.let { b ->
        BorrarCategoriaDialog(
            estado = b,
            onConfirmar = viewModel::confirmarBorrado,
            onCancelar = viewModel::cancelarBorrado
        )
    }
}

// Una sección de la lista: cabecera y sus categorías (o un aviso si no hay ninguna).
private fun LazyListScope.seccion(
    titulo: String,
    categorias: List<CategoriaResponse>,
    onEditar: (CategoriaResponse) -> Unit,
    onBorrar: (CategoriaResponse) -> Unit
) {
    item(key = "cabecera-$titulo") {
        Text(
            titulo,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
        )
    }
    if (categorias.isEmpty()) {
        item(key = "vacia-$titulo") {
            Text(
                "Sin categorías de este tipo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        items(categorias, key = { it.id }) { categoria ->
            CategoriaItem(
                categoria = categoria,
                onEditar = { onEditar(categoria) },
                onBorrar = { onBorrar(categoria) }
            )
        }
    }
}

@Composable
private fun CategoriaItem(
    categoria: CategoriaResponse,
    onEditar: () -> Unit,
    onBorrar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(categoria.nombre, modifier = Modifier.weight(1f))
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Renombrar la categoría ${categoria.nombre}")
            }
            IconButton(onClick = onBorrar) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar la categoría ${categoria.nombre}",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}