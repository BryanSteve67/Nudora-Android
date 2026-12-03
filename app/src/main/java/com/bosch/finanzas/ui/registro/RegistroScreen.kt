package com.bosch.finanzas.ui.registro

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun RegistroScreen(
    onSesionIniciada: () -> Unit,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegistroViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val camposActivos = !estado.cargando && !estado.cuentaCreada

    val volver = {
        viewModel.reiniciar()
        onVolver()
    }
    BackHandler(onBack = volver)

    LaunchedEffect(estado.sesionIniciada) {
        if (estado.sesionIniciada) {
            onSesionIniciada()
            viewModel.reiniciar()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = estado.nombre,
            onValueChange = viewModel::alCambiarNombre,
            label = { Text("Nombre") },
            singleLine = true,
            enabled = camposActivos,
            isError = "nombre" in estado.erroresCampo,
            supportingText = { estado.erroresCampo["nombre"]?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = estado.email,
            onValueChange = viewModel::alCambiarEmail,
            label = { Text("Email") },
            singleLine = true,
            enabled = camposActivos,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = "email" in estado.erroresCampo,
            supportingText = { estado.erroresCampo["email"]?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = estado.contrasena,
            onValueChange = viewModel::alCambiarContrasena,
            label = { Text("Contraseña") },
            singleLine = true,
            enabled = camposActivos,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = "contrasena" in estado.erroresCampo,
            supportingText = {
                Text(estado.erroresCampo["contrasena"] ?: "Entre 8 y 72 caracteres")
            },
            modifier = Modifier.fillMaxWidth()
        )

        estado.error?.let { mensaje ->
            Spacer(Modifier.height(12.dp))
            Text(mensaje, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = viewModel::registrar,
            enabled = !estado.cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estado.cargando) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(if (estado.cuentaCreada) "Reintentar inicio de sesión" else "Crear cuenta")
            }
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = volver, enabled = !estado.cargando) {
            Text("Volver al inicio de sesión")
        }
    }
}