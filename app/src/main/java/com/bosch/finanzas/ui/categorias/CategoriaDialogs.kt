package com.bosch.finanzas.ui.categorias

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bosch.finanzas.data.remote.TipoCategoria
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

private fun etiquetaTipo(tipo: TipoCategoria) = when (tipo) {
    TipoCategoria.GASTO -> "Gasto"
    TipoCategoria.INGRESO -> "Ingreso"
}

@Composable
fun CategoriaFormDialog(
    estado: CategoriaFormUiState,
    onNombreCambia: (String) -> Unit,
    onTipoCambia: (TipoCategoria) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(if (estado.esNueva) "Nueva categoría" else "Renombrar categoría") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (estado.esNueva) {
                    // El tipo solo se elige al crear: después no se puede cambiar.
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OpcionTipo(
                            texto = "Gasto",
                            seleccionado = estado.tipo == TipoCategoria.GASTO,
                            habilitado = !estado.cargando,
                            modifier = Modifier.weight(1f)
                        ) { onTipoCambia(TipoCategoria.GASTO) }
                        OpcionTipo(
                            texto = "Ingreso",
                            seleccionado = estado.tipo == TipoCategoria.INGRESO,
                            habilitado = !estado.cargando,
                            modifier = Modifier.weight(1f)
                        ) { onTipoCambia(TipoCategoria.INGRESO) }
                    }
                } else {
                    Text(
                        "Tipo: ${etiquetaTipo(estado.tipo)} (no se puede cambiar)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(12.dp))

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
                estado.error?.let { mensaje ->
                    Spacer(Modifier.height(8.dp))
                    Text(mensaje, color = MaterialTheme.colorScheme.error)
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

@Composable
fun BorrarCategoriaDialog(
    estado: BorradoCategoriaUiState,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Eliminar categoría") },
        text = {
            Column {
                Text("¿Seguro que quieres eliminar la categoría «${estado.nombre}» (${etiquetaTipo(estado.tipo)})?")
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
                    Text("Eliminar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !estado.cargando) { Text("Cancelar") }
        }
    )
}

@Composable
private fun OpcionTipo(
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