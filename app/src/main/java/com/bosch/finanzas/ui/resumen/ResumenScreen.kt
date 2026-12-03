package com.bosch.finanzas.ui.resumen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.bosch.finanzas.ui.theme.finanzas

@Composable
fun ResumenScreen(
    modifier: Modifier = Modifier,
    viewModel: ResumenViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val idioma = remember { Locale.forLanguageTag("es-ES") }
    val formatoEuro = remember { NumberFormat.getCurrencyInstance(idioma) }
    val formatoPorcentaje = remember { NumberFormat.getPercentInstance(idioma) }
    val formatoMes = remember { DateTimeFormatter.ofPattern("LLLL yyyy", idioma) }

    val colorGastos = MaterialTheme.finanzas.barraGasto
    val colorIngresos = MaterialTheme.finanzas.barraIngreso

    // Se ejecuta cada vez que la pantalla entra en composición: los datos siempre están al día.
    LaunchedEffect(Unit) {
        viewModel.cargar(conIndicador = false)
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("Resumen", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        when (val s = estado) {
            ResumenUiState.Cargando -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }

            is ResumenUiState.Error -> Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(s.mensaje)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { viewModel.cargar() }) { Text("Reintentar") }
            }

            is ResumenUiState.Exito -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item(key = "selector") {
                    SelectorMes(
                        titulo = s.resumen.mes.format(formatoMes)
                            .replaceFirstChar { it.titlecase(idioma) },
                        onAnterior = viewModel::mesAnterior,
                        onSiguiente = viewModel::mesSiguiente
                    )
                }

                if (!s.hayCuentas) {
                    item(key = "sin-cuentas") {
                        Text("Aún no tienes cuentas. Crea una en la pestaña Cuentas.")
                    }
                } else if (s.resumen.numTransacciones == 0) {
                    item(key = "sin-transacciones") { Text("No hay transacciones en este mes.") }
                } else {
                    item(key = "totales") { TarjetaTotales(s.resumen, formatoEuro) }
                    seccion(
                        titulo = "Gastos por categoría",
                        vacio = "Sin gastos este mes.",
                        categorias = s.resumen.gastosPorCategoria,
                        color = colorGastos,
                        formatoEuro = formatoEuro,
                        formatoPorcentaje = formatoPorcentaje
                    )
                    seccion(
                        titulo = "Ingresos por categoría",
                        vacio = "Sin ingresos este mes.",
                        categorias = s.resumen.ingresosPorCategoria,
                        color = colorIngresos,
                        formatoEuro = formatoEuro,
                        formatoPorcentaje = formatoPorcentaje
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectorMes(titulo: String, onAnterior: () -> Unit, onSiguiente: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onAnterior) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mes anterior")
        }
        Text(titulo, style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = onSiguiente) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Mes siguiente")
        }
    }
}

@Composable
private fun TarjetaTotales(resumen: ResumenMes, formatoEuro: NumberFormat) {
    val balance = resumen.balance
    val colorBalance = when {
        balance.signum() > 0 -> MaterialTheme.finanzas.ingreso
        balance.signum() < 0 -> MaterialTheme.finanzas.gasto
        else -> MaterialTheme.colorScheme.onSurface
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            FilaTotal(
                etiqueta = "Ingresos",
                texto = "+" + formatoEuro.format(resumen.ingresos),
                color = MaterialTheme.finanzas.ingreso
            )
            Spacer(Modifier.height(4.dp))
            FilaTotal(
                etiqueta = "Gastos",
                texto = "-" + formatoEuro.format(resumen.gastos),
                color = MaterialTheme.finanzas.gasto
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            FilaTotal(
                etiqueta = "Balance del mes",
                texto = (if (balance.signum() > 0) "+" else "") + formatoEuro.format(balance),
                color = colorBalance
            )
        }
    }
}

@Composable
private fun FilaTotal(etiqueta: String, texto: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(etiqueta, style = MaterialTheme.typography.bodyLarge)
        Text(texto, color = color, style = MaterialTheme.typography.bodyLarge)
    }
}

// Una sección de la lista: título y una fila por categoría (o un aviso si no hay ninguna).
private fun LazyListScope.seccion(
    titulo: String,
    vacio: String,
    categorias: List<ResumenCategoria>,
    color: Color,
    formatoEuro: NumberFormat,
    formatoPorcentaje: NumberFormat
) {
    item(key = "titulo-$titulo") {
        Text(
            titulo,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
    if (categorias.isEmpty()) {
        item(key = "vacio-$titulo") {
            Text(
                vacio,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        items(categorias, key = { "$titulo-${it.categoriaId}" }) { categoria ->
            FilaCategoria(categoria, color, formatoEuro, formatoPorcentaje)
        }
    }
}

@Composable
private fun FilaCategoria(
    categoria: ResumenCategoria,
    color: Color,
    formatoEuro: NumberFormat,
    formatoPorcentaje: NumberFormat
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(categoria.nombre, modifier = Modifier.weight(1f))
            Text(
                "${formatoEuro.format(categoria.total)} · ${formatoPorcentaje.format(categoria.proporcion)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { categoria.proporcion.toFloat() },
            color = color,
            modifier = Modifier.fillMaxWidth()
        )
    }
}