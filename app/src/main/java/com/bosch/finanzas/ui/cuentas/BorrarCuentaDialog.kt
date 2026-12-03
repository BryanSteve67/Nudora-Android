package com.bosch.finanzas.ui.cuentas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BorrarCuentaDialog(
    estado: BorradoUiState,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Eliminar cuenta") },
        text = {
            Column {
                if (estado.conTransacciones) {
                    Text(
                        "La cuenta «${estado.nombre}» tiene transacciones. " +
                                "Si continúas, se eliminarán también todas sus transacciones. " +
                                "Esta acción no se puede deshacer."
                    )
                } else {
                    Text("¿Seguro que quieres eliminar la cuenta «${estado.nombre}»?")
                }
                estado.error?.let { mensaje ->
                    Spacer(Modifier.height(8.dp))
                    Text(mensaje, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                enabled = !estado.cargando,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (estado.conTransacciones) "Eliminar cuenta y transacciones" else "Eliminar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !estado.cargando) { Text("Cancelar") }
        }
    )
}