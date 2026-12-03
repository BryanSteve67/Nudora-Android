package com.bosch.finanzas.ui.transacciones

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bosch.finanzas.data.remote.TipoCategoria
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import androidx.compose.material.icons.filled.Edit
import com.bosch.finanzas.ui.theme.finanzas

@Composable
fun TransaccionesScreen(
    cuentaId: Long,
    cuentaNombre: String,
    onVolver: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (transaccionId: Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaccionesViewModel = viewModel(factory = TransaccionesViewModel.fabrica(cuentaId))
) {
    val estado by viewModel.estado.collectAsState()
    val formatoEuro = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES")) }
    val formatoFecha = remember {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.forLanguageTag("es-ES"))
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a mis cuentas")
                }
                Text(cuentaNombre, style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.height(16.dp))

            when (val s = estado) {
                TransaccionesUiState.Cargando -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }

                is TransaccionesUiState.Error -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(s.mensaje)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.cargar() }) { Text("Reintentar") }
                }

                is TransaccionesUiState.Exito -> if (s.transacciones.isEmpty()) {
                    Text("Esta cuenta aún no tiene transacciones. Pulsa + para añadir la primera.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        // Espacio al final para que el botón + no tape la última fila.
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(s.transacciones, key = { it.id }) { transaccion ->
                            TransaccionItem(
                                transaccion = transaccion,
                                formatoEuro = formatoEuro,
                                formatoFecha = formatoFecha,
                                onEditar = { onEditar(transaccion.id) }
                            )
                        }
                    }
                }
            }
        }

        if (estado is TransaccionesUiState.Exito) {
            FloatingActionButton(
                onClick = onNueva,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva transacción")
            }
        }
    }
}

@Composable
private fun TransaccionItem(
    transaccion: TransaccionResponse,
    formatoEuro: NumberFormat,
    formatoFecha: DateTimeFormatter,
    onEditar: () -> Unit
) {
    val descripcion = transaccion.descripcion?.takeIf { it.isNotBlank() }
    val titulo = descripcion ?: transaccion.categoriaNombre
    val fechaTexto = transaccion.fecha.format(formatoFecha)
    val subtitulo = if (descripcion != null) "${transaccion.categoriaNombre} · $fechaTexto" else fechaTexto

    val esGasto = transaccion.tipo == TipoCategoria.GASTO
    // El signo va en el texto además del color, para no depender solo del color.
    val importeTexto = (if (esGasto) "-" else "+") + formatoEuro.format(transaccion.importe)

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.bodyLarge)
                Text(
                    subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                importeTexto,
                color = if (esGasto) MaterialTheme.finanzas.gasto else MaterialTheme.finanzas.ingreso
            )
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar la transacción $titulo")
            }
        }
    }
}