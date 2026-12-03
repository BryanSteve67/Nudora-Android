package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.remote.TipoCategoria
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.io.File
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

// Prueba el almacén real, con archivos de verdad (en una carpeta temporal).
class AlmacenInvitadoArchivoTest {

    @get:Rule
    val carpeta = TemporaryFolder()

    private fun almacen() = AlmacenInvitadoArchivo(File(carpeta.root, "invitado.json"))

    @Test
    fun guardaYRecuperaLosDatosSinPerderPrecision() {
        val ahora = "2026-11-23T00:00:00Z"
        val datos = DatosInvitado.inicial(ahora).copy(
            siguienteId = 20,
            cuentas = listOf(CuentaGuardada(14, "Efectivo", BigDecimal("100.00"), ahora)),
            transacciones = listOf(
                TransaccionResponse(
                    id = 15, cuentaId = 14, categoriaId = 1, categoriaNombre = "Alimentación",
                    tipo = TipoCategoria.GASTO, importe = BigDecimal("30.50"),
                    fecha = LocalDate.of(2026, 11, 9), descripcion = null, creadoEn = ahora
                )
            )
        )
        val almacen = almacen()

        almacen.guardar(datos)

        assertEquals(datos, almacen.cargar())
    }

    @Test
    fun sinArchivoNoHayDatos() {
        assertNull(almacen().cargar())
    }

    @Test
    fun unArchivoIlegibleSeTrataComoSinDatos() {
        File(carpeta.root, "invitado.json").writeText("esto no es json")

        assertNull(almacen().cargar())
    }

    @Test
    fun borrarTodoEliminaElArchivo() {
        val almacen = almacen()
        almacen.guardar(DatosInvitado.inicial())

        almacen.borrarTodo()

        assertFalse(File(carpeta.root, "invitado.json").exists())
        assertNull(almacen.cargar())
    }
}