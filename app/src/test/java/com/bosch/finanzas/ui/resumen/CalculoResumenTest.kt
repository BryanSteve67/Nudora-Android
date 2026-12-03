package com.bosch.finanzas.ui.resumen

import com.bosch.finanzas.data.remote.TipoCategoria
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculoResumenTest {

    private val noviembre = YearMonth.of(2026, 11)

    private fun transaccion(
        id: Long,
        categoriaId: Long,
        nombre: String,
        tipo: TipoCategoria,
        importe: String,
        fecha: String
    ) = TransaccionResponse(
        id = id,
        cuentaId = 1,
        categoriaId = categoriaId,
        categoriaNombre = nombre,
        tipo = tipo,
        importe = BigDecimal(importe),
        fecha = LocalDate.parse(fecha),
        descripcion = null,
        creadoEn = "2026-11-01T00:00:00Z"
    )

    // Se compara con compareTo: BigDecimal("30.5") y BigDecimal("30.50") no son "equals".
    private fun assertImporte(esperado: String, real: BigDecimal) {
        assertEquals("Esperado $esperado y real $real", 0, BigDecimal(esperado).compareTo(real))
    }

    @Test
    fun sumaIngresosGastosYBalanceDelMes() {
        val lista = listOf(
            transaccion(1, 10, "Nómina", TipoCategoria.INGRESO, "1500.00", "2026-11-01"),
            transaccion(2, 1, "Alimentación", TipoCategoria.GASTO, "100.00", "2026-11-05"),
            transaccion(3, 2, "Ocio", TipoCategoria.GASTO, "50.00", "2026-11-20")
        )

        val resumen = calcularResumen(lista, noviembre)

        assertImporte("1500.00", resumen.ingresos)
        assertImporte("150.00", resumen.gastos)
        assertImporte("1350.00", resumen.balance)
        assertEquals(3, resumen.numTransacciones)
    }

    @Test
    fun ignoraLasTransaccionesDeOtrosMeses() {
        val lista = listOf(
            transaccion(1, 1, "Alimentación", TipoCategoria.GASTO, "100.00", "2026-10-31"),
            transaccion(2, 1, "Alimentación", TipoCategoria.GASTO, "40.00", "2026-11-01"),
            transaccion(3, 1, "Alimentación", TipoCategoria.GASTO, "60.00", "2026-12-01")
        )

        val resumen = calcularResumen(lista, noviembre)

        assertImporte("40.00", resumen.gastos)
        assertEquals(1, resumen.numTransacciones)
    }

    @Test
    fun agrupaPorIdYSumaLasTransaccionesDeLaMismaCategoria() {
        val lista = listOf(
            transaccion(1, 1, "Alimentación", TipoCategoria.GASTO, "100.00", "2026-11-02"),
            transaccion(2, 1, "Alimentación", TipoCategoria.GASTO, "50.00", "2026-11-09"),
            transaccion(3, 2, "Ocio", TipoCategoria.GASTO, "50.00", "2026-11-10")
        )

        val gastos = calcularResumen(lista, noviembre).gastosPorCategoria

        assertEquals(2, gastos.size)
        assertEquals("Alimentación", gastos[0].nombre) // la de mayor importe va primero
        assertImporte("150.00", gastos[0].total)
        assertImporte("50.00", gastos[1].total)
    }

    @Test
    fun categoriasConElMismoNombrePeroDistintoIdNoSeMezclan() {
        // "Otros" existe como categoría de gasto y como categoría de ingreso.
        val lista = listOf(
            transaccion(1, 9, "Otros", TipoCategoria.GASTO, "20.00", "2026-11-02"),
            transaccion(2, 13, "Otros", TipoCategoria.INGRESO, "70.00", "2026-11-03")
        )

        val resumen = calcularResumen(lista, noviembre)

        assertEquals(1, resumen.gastosPorCategoria.size)
        assertEquals(1, resumen.ingresosPorCategoria.size)
        assertImporte("20.00", resumen.gastosPorCategoria[0].total)
        assertImporte("70.00", resumen.ingresosPorCategoria[0].total)
    }

    @Test
    fun calculaLasProporcionesSobreElTotalDeSuTipo() {
        val lista = listOf(
            transaccion(1, 1, "Alimentación", TipoCategoria.GASTO, "75.00", "2026-11-02"),
            transaccion(2, 2, "Ocio", TipoCategoria.GASTO, "25.00", "2026-11-03")
        )

        val gastos = calcularResumen(lista, noviembre).gastosPorCategoria

        assertImporte("0.75", gastos[0].proporcion)
        assertImporte("0.25", gastos[1].proporcion)
    }

    @Test
    fun lasSumasDecimalesSonExactasYUnMesVacioNoDividePorCero() {
        val decimales = listOf(
            transaccion(1, 9, "Otros", TipoCategoria.GASTO, "0.10", "2026-11-02"),
            transaccion(2, 9, "Otros", TipoCategoria.GASTO, "0.20", "2026-11-03")
        )
        assertImporte("0.30", calcularResumen(decimales, noviembre).gastos)

        val vacio = calcularResumen(emptyList(), noviembre)
        assertImporte("0", vacio.ingresos)
        assertImporte("0", vacio.gastos)
        assertImporte("0", vacio.balance)
        assertEquals(0, vacio.numTransacciones)
        assertEquals(true, vacio.gastosPorCategoria.isEmpty())
    }
}