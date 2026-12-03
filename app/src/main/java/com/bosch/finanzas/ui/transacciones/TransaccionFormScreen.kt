package com.bosch.finanzas.ui.transacciones

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bosch.finanzas.data.remote.CategoriaResponse
import com.bosch.finanzas.data.remote.TipoCategoria
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import androidx.compose.material3.DisplayMode
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalConfiguration

// transaccionId == null: se crea una transacción; si no, se edita esa transacción.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransaccionFormScreen(
    cuentaId: Long,
    transaccionId: Long?,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransaccionFormViewModel = viewModel(
        factory = TransaccionFormViewModel.fabrica(cuentaId, transaccionId)
    )
) {
    val estado by viewModel.estado.collectAsState()
    var mostrarCalendario by rememberSaveable { mutableStateOf(false) }
    val formatoFecha = remember {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.forLanguageTag("es-ES"))
    }
    val errorDatos = estado.errorDatos
    val ocupado = estado.guardando || estado.borrando
    // Los campos solo se pueden tocar cuando los datos están cargados y no hay nada en curso.
    val editable = !ocupado && !estado.cargandoDatos && errorDatos == null

    // Al guardar o borrar con éxito se vuelve al listado.
    LaunchedEffect(estado.finalizada) {
        if (estado.finalizada) onVolver()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver, enabled = !ocupado) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver sin guardar")
            }
            Text(
                if (viewModel.esEdicion) "Editar transacción" else "Nueva transacción",
                style = MaterialTheme.typography.headlineMedium
            )
        }
        Spacer(Modifier.height(16.dp))

        // Tipo: solo filtra las categorías; el servidor lo deduce de la categoría elegida.
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonTipo("Gasto", estado.tipo == TipoCategoria.GASTO, editable, Modifier.weight(1f)) {
                viewModel.alCambiarTipo(TipoCategoria.GASTO)
            }
            BotonTipo("Ingreso", estado.tipo == TipoCategoria.INGRESO, editable, Modifier.weight(1f)) {
                viewModel.alCambiarTipo(TipoCategoria.INGRESO)
            }
        }
        Spacer(Modifier.height(16.dp))

        when {
            estado.cargandoDatos -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
                Text("Cargando datos...")
            }

            errorDatos != null -> Column {
                Text(errorDatos, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::cargarDatos) { Text("Reintentar") }
            }

            estado.categoriasDelTipo.isEmpty() -> Text("No tienes categorías de este tipo.")

            else -> SelectorCategoria(
                categorias = estado.categoriasDelTipo,
                seleccionada = estado.categoriaId,
                error = estado.erroresCampo["categoriaId"],
                habilitado = editable,
                onElegir = viewModel::alElegirCategoria
            )
        }
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = estado.importe,
            onValueChange = viewModel::alCambiarImporte,
            label = { Text("Importe (€)") },
            singleLine = true,
            enabled = editable,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = "importe" in estado.erroresCampo,
            supportingText = { Text(estado.erroresCampo["importe"] ?: "Siempre positivo, máximo 2 decimales") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        CampoPulsable(
            valor = estado.fecha.format(formatoFecha),
            etiqueta = "Fecha",
            icono = {
                Icon(Icons.Default.DateRange, contentDescription = null)
            },
            error = estado.erroresCampo["fecha"],
            habilitado = editable,
            onPulsar = { mostrarCalendario = true }
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = estado.descripcion,
            onValueChange = viewModel::alCambiarDescripcion,
            label = { Text("Descripción (opcional)") },
            maxLines = 3,
            enabled = editable,
            isError = "descripcion" in estado.erroresCampo,
            supportingText = {
                Text(estado.erroresCampo["descripcion"] ?: "${estado.descripcion.length}/255")
            },
            modifier = Modifier.fillMaxWidth()
        )

        estado.error?.let { mensaje ->
            Spacer(Modifier.height(8.dp))
            Text(mensaje, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = viewModel::guardar,
            enabled = editable,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estado.guardando) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Guardar")
            }
        }

        // Solo al editar una transacción ya cargada.
        if (viewModel.esEdicion && !estado.cargandoDatos && errorDatos == null) {
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = viewModel::pedirBorrado,
                enabled = !ocupado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Eliminar transacción", color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (mostrarCalendario) {
        // En pantallas poco altas (el móvil girado) el calendario no cabe entero:
        // se usa el modo de escritura, que es compacto.
        val pantallaBaja = LocalConfiguration.current.screenHeightDp < 600

        // Si la orientación cambia con el calendario abierto, se vuelve a crear con el modo adecuado.
        key(pantallaBaja) {
            // El selector trabaja en milisegundos UTC, por eso se convierte con ZoneOffset.UTC.
            val calendario = rememberDatePickerState(
                initialSelectedDateMillis =
                    estado.fecha.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
                initialDisplayMode = if (pantallaBaja) DisplayMode.Input else DisplayMode.Picker
            )
            DatePickerDialog(
                onDismissRequest = { mostrarCalendario = false },
                confirmButton = {
                    TextButton(
                        // En el modo de escritura, una fecha incompleta o inválida no se puede aceptar.
                        enabled = calendario.selectedDateMillis != null,
                        onClick = {
                            calendario.selectedDateMillis?.let { milis ->
                                viewModel.alCambiarFecha(
                                    Instant.ofEpochMilli(milis).atZone(ZoneOffset.UTC).toLocalDate()
                                )
                            }
                            mostrarCalendario = false
                        }
                    ) { Text("Aceptar") }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarCalendario = false }) { Text("Cancelar") }
                }
            ) {
                DatePicker(state = calendario, showModeToggle = !pantallaBaja)
            }
        }
    }

    if (estado.confirmandoBorrado) {
        AlertDialog(
            onDismissRequest = viewModel::cancelarBorrado,
            title = { Text("Eliminar transacción") },
            text = {
                Column {
                    Text("¿Seguro que quieres eliminar esta transacción? Esta acción no se puede deshacer.")
                    estado.errorBorrado?.let { mensaje ->
                        Spacer(Modifier.height(8.dp))
                        Text(mensaje, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::confirmarBorrado,
                    enabled = !estado.borrando,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    if (estado.borrando) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Eliminar")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelarBorrado, enabled = !estado.borrando) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun BotonTipo(
    texto: String,
    seleccionado: Boolean,
    habilitado: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    if (seleccionado) {
        Button(onClick = onClick, enabled = habilitado, modifier = modifier) { Text(texto) }
    } else {
        OutlinedButton(onClick = onClick, enabled = habilitado, modifier = modifier) { Text(texto) }
    }
}

// Campo de solo lectura que reacciona al toque (para abrir el calendario).
@Composable
private fun CampoPulsable(
    valor: String,
    etiqueta: String,
    icono: @Composable () -> Unit,
    error: String?,
    habilitado: Boolean,
    onPulsar: () -> Unit
) {
    Box {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            enabled = habilitado,
            label = { Text(etiqueta) },
            trailingIcon = icono,
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        // Capa transparente que recibe el toque: un campo de solo lectura no lo hace por sí solo.
        Box(Modifier.matchParentSize().clickable(enabled = habilitado, onClick = onPulsar))
    }
}

@Composable
private fun SelectorCategoria(
    categorias: List<CategoriaResponse>,
    seleccionada: Long?,
    error: String?,
    habilitado: Boolean,
    onElegir: (Long) -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    val nombre = categorias.firstOrNull { it.id == seleccionada }?.nombre ?: ""

    Box {
        OutlinedTextField(
            value = nombre,
            onValueChange = {},
            readOnly = true,
            enabled = habilitado,
            label = { Text("Categoría") },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable(enabled = habilitado) { abierto = true })
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            categorias.forEach { categoria ->
                DropdownMenuItem(
                    text = { Text(categoria.nombre) },
                    onClick = {
                        onElegir(categoria.id)
                        abierto = false
                    }
                )
            }
        }
    }
}