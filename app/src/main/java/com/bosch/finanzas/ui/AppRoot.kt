package com.bosch.finanzas.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.bosch.finanzas.data.TokenStore
import com.bosch.finanzas.data.local.InvitadoLocal
import com.bosch.finanzas.data.remote.SesionEventos
import com.bosch.finanzas.ui.avisos.AvisosEventos
import com.bosch.finanzas.ui.categorias.CategoriasScreen
import com.bosch.finanzas.ui.cuentas.CuentasScreen
import com.bosch.finanzas.ui.login.LoginScreen
import com.bosch.finanzas.ui.navegacion.CategoriasRoute
import com.bosch.finanzas.ui.navegacion.CuentasRoute
import com.bosch.finanzas.ui.navegacion.EditarTransaccionRoute
import com.bosch.finanzas.ui.navegacion.LoginRoute
import com.bosch.finanzas.ui.navegacion.NuevaTransaccionRoute
import com.bosch.finanzas.ui.navegacion.RegistroRoute
import com.bosch.finanzas.ui.navegacion.ResumenRoute
import com.bosch.finanzas.ui.navegacion.TransaccionesRoute
import com.bosch.finanzas.ui.registro.RegistroScreen
import com.bosch.finanzas.ui.resumen.ResumenScreen
import com.bosch.finanzas.ui.transacciones.TransaccionFormScreen
import com.bosch.finanzas.ui.transacciones.TransaccionesScreen
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union

@Composable
fun AppRoot(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()

    // Márgenes seguros: barras del sistema y recorte de pantalla (la cámara).
    // En horizontal el recorte queda a un lado y el contenido no debe quedar debajo.
    val margenesSeguros = WindowInsets.systemBars.union(WindowInsets.displayCutout)

    // Se calcula una sola vez: si cambiara en cada recomposición, el NavHost se reiniciaría.
    val inicio = remember<Any> {
        if (TokenStore.haySesionValida()) CuentasRoute else LoginRoute()
    }

    // ¿La sesión actual es de invitado? Decide qué pestañas hay y qué se muestra en Cuentas.
    var esInvitado by remember { mutableStateOf(TokenStore.esInvitado()) }

    // Pantalla actual: decide si se ve la barra y qué pestaña está seleccionada.
    val entradaActual by navController.currentBackStackEntryAsState()
    val destino = entradaActual?.destination
    val enCuentas = destino?.hasRoute(CuentasRoute::class) == true
    val enResumen = destino?.hasRoute(ResumenRoute::class) == true
    val enCategorias = destino?.hasRoute(CategoriasRoute::class) == true

    // Cambia de pestaña sin apilar pantallas: se vuelve a Cuentas (la base) y se abre la elegida.
    fun irAPestana(ruta: Any) {
        navController.navigate(ruta) {
            popUpTo<CuentasRoute>()
            launchSingleTop = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = margenesSeguros,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            // La barra solo aparece en las pantallas principales.
            if (enCuentas || enResumen || enCategorias) {
                NavigationBar(
                    windowInsets = margenesSeguros.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                ) {
                    NavigationBarItem(
                        selected = enCuentas,
                        onClick = { irAPestana(CuentasRoute) },
                        icon = { Icon(Icons.Default.AccountBox, contentDescription = null) },
                        label = { Text("Cuentas") }
                    )
                    NavigationBarItem(
                        selected = enResumen,
                        onClick = { irAPestana(ResumenRoute) },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        label = { Text("Resumen") }
                    )
                    // En modo invitado las categorías son fijas: no hay nada que gestionar.
                    if (!esInvitado) {
                        NavigationBarItem(
                            selected = enCategorias,
                            onClick = { irAPestana(CategoriasRoute) },
                            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                            label = { Text("Categorías") }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable<LoginRoute> { entrada ->
                val ruta = entrada.toRoute<LoginRoute>()
                LoginScreen(
                    sesionCaducada = ruta.sesionCaducada,
                    onLoginOk = {
                        navController.navigate(CuentasRoute) {
                            popUpTo<LoginRoute> { inclusive = true }
                        }
                    },
                    onIrARegistro = { navController.navigate(RegistroRoute) },
                    onInvitado = {
                        TokenStore.activarInvitado()
                        esInvitado = true
                        navController.navigate(CuentasRoute) {
                            popUpTo<LoginRoute> { inclusive = true }
                        }
                    }
                )
            }

            composable<RegistroRoute> {
                RegistroScreen(
                    onSesionIniciada = {
                        navController.navigate(CuentasRoute) {
                            popUpTo<LoginRoute> { inclusive = true }
                        }
                    },
                    onVolver = { navController.popBackStack() }
                )
            }

            composable<CuentasRoute> {
                CuentasScreen(
                    esInvitado = esInvitado,
                    onAbrirCuenta = { id, nombre ->
                        navController.navigate(TransaccionesRoute(id, nombre))
                    },
                    onCerrarSesion = {
                        alcance.launch {
                            // Un invitado pierde sus datos al cerrar la sesión
                            // (la pantalla ya ha pedido confirmación antes de llegar aquí).
                            if (TokenStore.esInvitado()) InvitadoLocal.base.borrarTodo()
                            TokenStore.limpiar()
                            esInvitado = false
                            navController.navigate(LoginRoute()) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable<ResumenRoute> { ResumenScreen() }

            composable<CategoriasRoute> { CategoriasScreen() }

            composable<TransaccionesRoute> { entrada ->
                val ruta = entrada.toRoute<TransaccionesRoute>()
                TransaccionesScreen(
                    cuentaId = ruta.cuentaId,
                    cuentaNombre = ruta.cuentaNombre,
                    onVolver = { navController.popBackStack() },
                    onNueva = { navController.navigate(NuevaTransaccionRoute(ruta.cuentaId)) },
                    onEditar = { transaccionId ->
                        navController.navigate(EditarTransaccionRoute(ruta.cuentaId, transaccionId))
                    }
                )
            }

            composable<NuevaTransaccionRoute> { entrada ->
                val ruta = entrada.toRoute<NuevaTransaccionRoute>()
                TransaccionFormScreen(
                    cuentaId = ruta.cuentaId,
                    transaccionId = null,
                    onVolver = { navController.popBackStack() }
                )
            }

            composable<EditarTransaccionRoute> { entrada ->
                val ruta = entrada.toRoute<EditarTransaccionRoute>()
                TransaccionFormScreen(
                    cuentaId = ruta.cuentaId,
                    transaccionId = ruta.transaccionId,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }

    // Si cualquier llamada recibe un 401, se vuelve al login con un aviso.
    LaunchedEffect(Unit) {
        SesionEventos.caducada.collect {
            esInvitado = false
            navController.navigate(LoginRoute(sesionCaducada = true)) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    // Muestra los avisos que piden los ViewModels. Si llegan varios, se muestran uno tras otro.
    LaunchedEffect(Unit) {
        AvisosEventos.avisos.collect { mensaje ->
            snackbarHostState.showSnackbar(mensaje)
        }
    }
}