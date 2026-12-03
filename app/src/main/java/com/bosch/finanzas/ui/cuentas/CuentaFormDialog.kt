package com.bosch.finanzas.ui.cuentas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun CuentaFormDialog(
    estado: CuentaFormUiState,
    onNombreCambia: (String) -> Unit,
    onSaldoCambia: (String) -> Unit,
    onGuardar: () -> Unit,
    onEliminar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (estado.esNueva) "Nueva cuenta" else "Editar cuenta") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = estado.nombre,
                    onValueChange = onNombreCambia,
                    label = { Text("Nombre") },
                    singleLine = true,
                    enabled = !estado.cargando,
                    isError = "nombre" in estado.erroresCampo,
                    supportingText = { estado.erroresCampo["nombre"]?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = estado.saldoInicial,
                    onValueChange = onSaldoCambia,
                    label = { Text("Saldo inicial (€)") },
                    singleLine = true,
                    enabled = !estado.cargando,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = "saldoInicial" in estado.erroresCampo,
                    supportingText = {
                        Text(
                            estado.erroresCampo["saldoInicial"]
                                ?: if (estado.esNueva) "Opcional. Puede ser negativo." else "Puede ser negativo."
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                estado.error?.let { mensaje ->
                    Spacer(Modifier.height(8.dp))
                    Text(mensaje, color = MaterialTheme.colorScheme.error)
                }
                if (!estado.esNueva) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onEliminar, enabled = !estado.cargando) {
                        Text("Eliminar cuenta", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onGuardar, enabled = !estado.cargando) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Guardar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !estado.cargando) { Text("Cancelar") }
        }
    )
}