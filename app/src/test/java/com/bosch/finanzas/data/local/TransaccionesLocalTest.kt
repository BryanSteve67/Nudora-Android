package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.remote.TipoCategoria
import java.math.BigDecimal
import java.time.LocalDate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransaccionesLocalTest {

    private val base = BaseLocal(AlmacenEnMemoria())
    private val cuentas = CuentasLocal(base)
    private val transacciones = TransaccionesLocal(base)
    private val hoy = LocalDate.of(2026, 11, 9)

    // Ids de las categorías iniciales: 1 = Alimentación (gasto), 10 = Nómina (ingreso).
    private val alimentacion = 1L
    private val nomina = 10L

    private suspend fun nuevaCuenta(nombre: String = "Principal") =
        cuentas.crear(nombre, null).getOrThrow()

    @Test
    fun creaUnaTransaccionDeduciendoElTipoYElNombreDeLaCategoria() = runBlocking<Unit> {
        val cuenta = nuevaCuenta()

        val t = transacciones.crear(cuenta.id, alimentacion, BigDecimal("30.5"), hoy, "Compra").getOrThrow()

        assertEquals(TipoCategoria.GASTO, t.tipo)
        assertEquals("Alimentación", t.categoriaNombre)
        assertEquals("Compra", t.descripcion)
        assertEquals(2, t.importe.scale()) // siempre con 2 decimales, como en el servidor
    }

    @Test
    fun rechazaImportesQueNoSonPositivos() = runBlocking<Unit> {
        val cuenta = nuevaCuenta()

        val cero = transacciones.crear(cuenta.id, alimentacion, BigDecimal("0"), hoy, "").fallo(400)
        val negativo = transacciones.crear(cuenta.id, alimentacion, BigDecimal("-5"), hoy, "").fallo(400)

        assertTrue(cero.erroresPorCampo.containsKey("importe"))
        assertTrue(negativo.erroresPorCampo.containsKey("importe"))
    }

    @Test
    fun rechazaMasDeDosDecimales() = runBlocking<Unit> {
        val cuenta = nuevaCuenta()

        val error = transacciones.crear(cuenta.id, alimentacion, BigDecimal("10.123"), hoy, "").fallo(400)

        assertTrue(error.erroresPorCampo.containsKey("importe"))
    }

    @Test
    fun rechazaUnaCategoriaInexistente() = runBlocking<Unit> {
        val cuenta = nuevaCuenta()

        val error = transacciones.crear(cuenta.id, 999, BigDecimal("10.00"), hoy, "").fallo(400)

        assertTrue(error.erroresPorCampo.containsKey("categoriaId"))
    }

    @Test
    fun unaCuentaInexistenteDa404() = runBlocking<Unit> {
        transacciones.listar(999).fallo(404)
        transacciones.crear(999, alimentacion, BigDecimal("10.00"), hoy, "").fallo(404)
    }

    @Test
    fun modificarPuedeCambiarDeGastoAIngresoConservandoSuIdentidad() = runBlocking<Unit> {
        val cuenta = nuevaCuenta()
        val original = transacciones.crear(cuenta.id, alimentacion, BigDecimal("30.00"), hoy, "").getOrThrow()

        val cambiada = transacciones.modificar(
            cuenta.id, original.id, nomina, BigDecimal("45.00"), hoy.plusDays(1), "Extra"
        ).getOrThrow()

        assertEquals(TipoCategoria.INGRESO, cambiada.tipo)
        assertEquals(original.id, cambiada.id)
        assertEquals(original.creadoEn, cambiada.creadoEn)
        assertImporte("45.00", cambiada.importe)
        assertEquals(hoy.plusDays(1), cambiada.fecha)
    }

    @Test
    fun unaTransaccionNoSeObtieneDesdeOtraCuenta() = runBlocking<Unit> {
        val a = nuevaCuenta("A")
        val b = nuevaCuenta("B")
        val t = transacciones.crear(a.id, alimentacion, BigDecimal("10.00"), hoy, "").getOrThrow()

        transacciones.obtener(b.id, t.id).fallo(404)
        assertTrue(transacciones.obtener(a.id, t.id).isSuccess)
    }

    @Test
    fun borrarEliminaLaTransaccionYUnSegundoBorradoDa404() = runBlocking<Unit> {
        val cuenta = nuevaCuenta()
        val t = transacciones.crear(cuenta.id, alimentacion, BigDecimal("10.00"), hoy, "").getOrThrow()

        assertTrue(transacciones.borrar(cuenta.id, t.id).isSuccess)
        assertTrue(transacciones.listar(cuenta.id).getOrThrow().isEmpty())
        transacciones.borrar(cuenta.id, t.id).fallo(404)
    }

    @Test
    fun laDescripcionEnBlancoSeGuardaComoNula() = runBlocking<Unit> {
        val cuenta = nuevaCuenta()

        val t = transacciones.crear(cuenta.id, alimentacion, BigDecimal("10.00"), hoy, "   ").getOrThrow()

        assertNull(t.descripcion)
    }

    @Test
    fun lasSumasDecimalesSonExactas() = runBlocking<Unit> {
        val cuenta = nuevaCuenta()
        transacciones.crear(cuenta.id, alimentacion, BigDecimal("0.10"), hoy, "").getOrThrow()
        transacciones.crear(cuenta.id, alimentacion, BigDecimal("0.20"), hoy, "").getOrThrow()

        val saldo = cuentas.listar().getOrThrow().single().saldo

        assertImporte("-0.30", saldo)
    }

    @Test
    fun losIdentificadoresSonUnicosYCrecientes() = runBlocking<Unit> {
        val cuenta = nuevaCuenta()
        val t1 = transacciones.crear(cuenta.id, alimentacion, BigDecimal("1.00"), hoy, "").getOrThrow()
        val t2 = transacciones.crear(cuenta.id, alimentacion, BigDecimal("2.00"), hoy, "").getOrThrow()

        assertTrue(cuenta.id > 13) // después de las 13 categorías iniciales
        assertTrue(t1.id > cuenta.id)
        assertTrue(t2.id > t1.id)
    }
}