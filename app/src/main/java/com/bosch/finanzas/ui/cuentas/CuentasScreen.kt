package com.bosch.finanzas.ui.cuentas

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bosch.finanzas.data.remote.CuentaResponse
import com.bosch.finanzas.ui.theme.finanzas
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CuentasScreen(
    esInvitado: Boolean,
    onAbrirCuenta: (id: Long, nombre: String) -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    // Con Navigation Compose, este ViewModel pertenece a esta pantalla de la pila.
    viewModel: CuentasViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val formulario by viewModel.formulario.collectAsState()
    val borrado by viewModel.borrado.collectAsState()
    val formatoEuro = remember { NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES")) }
    var confirmandoSalida by rememberSaveable { mutableStateOf(false) }

    // Se ejecuta cada vez que la pantalla entra en composición: los saldos siempre están al día.
    LaunchedEffect(Unit) {
        viewModel.cargar(conIndicador = false)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mis cuentas", style = MaterialTheme.typography.headlineMedium)
                TextButton(
                    onClick = {
                        // Un invitado con datos pierde todo al salir, así que antes se le pide confirmación.
                        // Si no tiene cuentas (y por tanto tampoco transacciones) no hay nada que perder.
                        // Mientras la lista no está cargada no se sabe, y se pregunta por precaución.
                        val hayDatos = (estado as? CuentasUiState.Exito)?.cuentas?.isNotEmpty() ?: true
                        if (esInvitado && hayDatos) confirmandoSalida = true else onCerrarSesion()
                    }
                ) { Text("Cerrar sesión") }
            }
            Spacer(Modifier.height(16.dp))

            if (esInvitado) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Modo invitado: tus datos se guardan solo en este móvil " +
                                "y se borrarán al cerrar la sesión.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            when (val s = estado) {
                CuentasUiState.Cargando -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }

                is CuentasUiState.Error -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(s.mensaje)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.cargar() }) { Text("Reintentar") }
                }

                is CuentasUiState.Exito -> if (s.cuentas.isEmpty()) {
                    Text("Aún no tienes cuentas. Pulsa + para crear la primera.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        // Espacio al final para que el botón + no tape la última cuenta.
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(s.cuentas, key = { it.id }) { cuenta ->
                            CuentaItem(
                                cuenta = cuenta,
                                formatoEuro = formatoEuro,
                                onAbrir = { onAbrirCuenta(cuenta.id, cuenta.nombre) },
                                onEditar = { viewModel.editarCuenta(cuenta) }
                            )
                        }
                    }
                }
            }
        }

        if (estado is CuentasUiState.Exito) {
            FloatingActionButton(
                onClick = { viewModel.nuevaCuenta() },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva cuenta")
            }
        }
    }

    formulario?.let { f ->
        CuentaFormDialog(
            estado = f,
            onNombreCambia = viewModel::alCambiarNombre,
            onSaldoCambia = viewModel::alCambiarSaldo,
            onGuardar = viewModel::guardar,
            onEliminar = viewModel::pedirBorrado,
            onCancelar = viewModel::cerrarFormulario
        )
    }

    borrado?.let { b ->
        BorrarCuentaDialog(
            estado = b,
            onConfirmar = viewModel::confirmarBorrado,
            onCancelar = viewModel::cancelarBorrado
        )
    }

    if (confirmandoSalida) {
        AlertDialog(
            onDismissRequest = { confirmandoSalida = false },
            title = { Text("Cerrar sesión de invitado") },
            text = {
                Text(
                    "Se borrarán todos los datos de este modo: cuentas y transacciones. " +
                            "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmandoSalida = false
                        onCerrarSesion()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Borrar datos y salir") }
            },
            dismissButton = {
                TextButton(onClick = { confirmandoSalida = false }) { Text("Cancelar") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CuentaItem(
    cuenta: CuentaResponse,
    formatoEuro: NumberFormat,
    onAbrir: () -> Unit,
    onEditar: () -> Unit
) {
    Card(onClick = onAbrir, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(cuenta.nombre, modifier = Modifier.weight(1f))
            Text(
                text = formatoEuro.format(cuenta.saldo),
                color = if (cuenta.saldo.signum() < 0) {
                    MaterialTheme.finanzas.gasto
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar la cuenta ${cuenta.nombre}")
            }
        }
    }
}