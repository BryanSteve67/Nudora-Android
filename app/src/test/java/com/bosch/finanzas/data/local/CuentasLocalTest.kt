package com.bosch.finanzas.data.local

import java.math.BigDecimal
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CuentasLocalTest {

    private val almacen = AlmacenEnMemoria()
    private val base = BaseLocal(almacen)
    private val cuentas = CuentasLocal(base)
    private val transacciones = TransaccionesLocal(base)
    private val hoy = LocalDate.of(2026, 11, 9)

    // Ids de las categorías iniciales: 1 = Alimentación (gasto), 10 = Nómina (ingreso).
    private val alimentacion = 1L
    private val nomina = 10L

    @Test
    fun creaUnaCuentaSinSaldoConSaldoCero() = runBlocking<Unit> {
        val cuenta = cuentas.crear("Efectivo", null).getOrThrow()

        assertImporte("0", cuenta.saldoInicial)
        assertImporte("0", cuenta.saldo)
        assertEquals(listOf(cuenta.id), cuentas.listar().getOrThrow().map { it.id })
    }

    @Test
    fun admiteUnSaldoInicialNegativo() = runBlocking<Unit> {
        val cuenta = cuentas.crear("Tarjeta", BigDecimal("-20.50")).getOrThrow()

        assertImporte("-20.50", cuenta.saldo)
    }

    @Test
    fun rechazaUnNombreDuplicado() = runBlocking<Unit> {
        cuentas.crear("Efectivo", null).getOrThrow()

        cuentas.crear("Efectivo", null).fallo(409)

        assertEquals(1, cuentas.listar().getOrThrow().size)
    }

    @Test
    fun rechazaUnNombreVacio() = runBlocking<Unit> {
        val error = cuentas.crear("   ", null).fallo(400)

        assertTrue(error.erroresPorCampo.containsKey("nombre"))
    }

    @Test
    fun rechazaUnSaldoInicialConTresDecimales() = runBlocking<Unit> {
        val error = cuentas.crear("Efectivo", BigDecimal("1.234")).fallo(400)

        assertTrue(error.erroresPorCampo.containsKey("saldoInicial"))
    }

    @Test
    fun modificarUnaCuentaInexistenteDa404() = runBlocking<Unit> {
        cuentas.modificar(999, "Otra", BigDecimal.ZERO).fallo(404)
    }

    @Test
    fun modificarPermiteConservarSuNombreYRechazaElDeOtraCuenta() = runBlocking<Unit> {
        val a = cuentas.crear("A", null).getOrThrow()
        cuentas.crear("B", null).getOrThrow()

        assertTrue(cuentas.modificar(a.id, "A", BigDecimal("5.00")).isSuccess)
        cuentas.modificar(a.id, "B", BigDecimal("5.00")).fallo(409)
    }

    @Test
    fun elSaldoSeCalculaConIngresosYGastos() = runBlocking<Unit> {
        val cuenta = cuentas.crear("Principal", BigDecimal("100.00")).getOrThrow()
        transacciones.crear(cuenta.id, nomina, BigDecimal("1500.00"), hoy, "").getOrThrow()
        transacciones.crear(cuenta.id, alimentacion, BigDecimal("30.50"), hoy, "").getOrThrow()

        val saldo = cuentas.listar().getOrThrow().single().saldo

        assertImporte("1569.50", saldo)
    }

    @Test
    fun borrarUnaCuentaConTransaccionesExigeConfirmacion() = runBlocking<Unit> {
        val cuenta = cuentas.crear("Principal", null).getOrThrow()
        transacciones.crear(cuenta.id, alimentacion, BigDecimal("10.00"), hoy, "").getOrThrow()

        cuentas.borrar(cuenta.id, confirmar = false).fallo(409)
        assertEquals(1, cuentas.listar().getOrThrow().size)

        assertTrue(cuentas.borrar(cuenta.id, confirmar = true).isSuccess)
        assertTrue(cuentas.listar().getOrThrow().isEmpty())
        assertTrue(almacen.datos!!.transacciones.isEmpty()) // se borraron también sus transacciones
    }

    @Test
    fun borrarUnaCuentaSinTransaccionesNoExigeConfirmacion() = runBlocking<Unit> {
        val cuenta = cuentas.crear("Vacía", null).getOrThrow()

        assertTrue(cuentas.borrar(cuenta.id, confirmar = false).isSuccess)
        assertTrue(cuentas.listar().getOrThrow().isEmpty())
    }

    @Test
    fun borrarUnaCuentaInexistenteDa404() = runBlocking<Unit> {
        cuentas.borrar(999, confirmar = true).fallo(404)
    }
}