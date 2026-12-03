package com.bosch.finanzas.data.local

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersistenciaLocalTest {

    @Test
    fun lasEscriturasSeRecuperanConUnaBaseNueva() = runBlocking<Unit> {
        val almacen = AlmacenEnMemoria()
        CuentasLocal(BaseLocal(almacen)).crear("Efectivo", null).getOrThrow()

        // Una base nueva sobre el mismo almacén simula cerrar y reabrir la app.
        val reabierta = CuentasLocal(BaseLocal(almacen))

        assertEquals(listOf("Efectivo"), reabierta.listar().getOrThrow().map { it.nombre })
    }

    @Test
    fun unaOperacionFallidaNoGuardaNada() = runBlocking<Unit> {
        val almacen = AlmacenEnMemoria()
        val cuentas = CuentasLocal(BaseLocal(almacen))
        cuentas.crear("Efectivo", null).getOrThrow()
        val guardadosAntes = almacen.veces

        cuentas.crear("Efectivo", null).fallo(409)

        assertEquals(guardadosAntes, almacen.veces)
    }

    @Test
    fun borrarTodoDejaLaAppComoNueva() = runBlocking<Unit> {
        val almacen = AlmacenEnMemoria()
        val base = BaseLocal(almacen)
        CuentasLocal(base).crear("Efectivo", null).getOrThrow()

        base.borrarTodo()

        assertNull(almacen.datos)
        assertTrue(CuentasLocal(base).listar().getOrThrow().isEmpty())
        assertEquals(13, CategoriasLocal(base).listar().getOrThrow().size)
    }
}