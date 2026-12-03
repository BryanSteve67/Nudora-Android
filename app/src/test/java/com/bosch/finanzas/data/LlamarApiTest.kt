package com.bosch.finanzas.data

import com.bosch.finanzas.data.local.fallo
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

// Prueba el traductor de errores sin servidor: se fabrican las respuestas de error a mano.
class LlamarApiTest {

    private fun errorHttp(codigo: Int, cuerpo: String = ""): HttpException =
        HttpException(
            Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType()))
        )

    @Test
    fun devuelveElValorSiLaLlamadaVaBien() = runBlocking<Unit> {
        val resultado = llamarApi { 42 }

        assertEquals(42, resultado.getOrThrow())
    }

    @Test
    fun unaRespuesta401SeTraduceAlMensajeDeSesionCaducada() = runBlocking<Unit> {
        val error = llamarApi<Unit> { throw errorHttp(401) }.fallo(401)

        assertEquals("Tu sesión ha caducado. Inicia sesión de nuevo.", error.message)
    }

    @Test
    fun unMensajePersonalizadoSustituyeAlMensajePorDefecto() = runBlocking<Unit> {
        val error = llamarApi<Unit>(mapOf(401 to "Email o contraseña incorrectos")) {
            throw errorHttp(401)
        }.fallo(401)

        assertEquals("Email o contraseña incorrectos", error.message)
    }

    @Test
    fun losCodigos404Y409ConservanSuCodigoHttp() = runBlocking<Unit> {
        val noExiste = llamarApi<Unit>(mapOf(404 to "No existe")) { throw errorHttp(404) }.fallo(404)
        val conflicto = llamarApi<Unit>(mapOf(409 to "Conflicto")) { throw errorHttp(409) }.fallo(409)

        assertEquals("No existe", noExiste.message)
        assertEquals("Conflicto", conflicto.message)
    }

    @Test
    fun un400ConErroresPorCampoLosExtraeDelCuerpo() = runBlocking<Unit> {
        val cuerpo = """
            {"status":400,"title":"Bad Request","detail":"Datos no válidos","instance":"/api/cuentas",
             "errores":{"nombre":"El nombre es obligatorio","saldoInicial":"Demasiados decimales"}}
        """.trimIndent()

        val error = llamarApi<Unit> { throw errorHttp(400, cuerpo) }.fallo(400)

        assertEquals("Revisa los datos introducidos", error.message)
        assertEquals("El nombre es obligatorio", error.erroresPorCampo["nombre"])
        assertEquals("Demasiados decimales", error.erroresPorCampo["saldoInicial"])
    }

    @Test
    fun un400SinCuerpoLegibleNoRompeNada() = runBlocking<Unit> {
        val error = llamarApi<Unit> { throw errorHttp(400, "esto no es json") }.fallo(400)

        assertEquals("Revisa los datos introducidos", error.message)
        assertTrue(error.erroresPorCampo.isEmpty())
    }

    @Test
    fun otrosCodigosMuestranElCodigoDelServidor() = runBlocking<Unit> {
        val error = llamarApi<Unit> { throw errorHttp(500) }.fallo(500)

        assertEquals("El servidor respondió con el error 500", error.message)
    }

    @Test
    fun unaCaidaDeRedSeConvierteEnUnMensajeDeConexion() = runBlocking<Unit> {
        val resultado = llamarApi<Unit> { throw IOException("sin red") }

        val error = resultado.exceptionOrNull() as ApiException
        assertTrue(error.message!!.startsWith("No se pudo conectar con el servidor"))
        assertNull(error.codigoHttp) // no hubo respuesta del servidor
    }

    @Test
    fun unaExcepcionInesperadaSeConvierteEnUnMensajeGenerico() = runBlocking<Unit> {
        val resultado = llamarApi<Unit> { throw IllegalStateException("algo raro") }

        val error = resultado.exceptionOrNull() as ApiException
        assertEquals("Respuesta inesperada del servidor", error.message)
    }

    @Test
    fun laCancelacionNoSeConvierteEnUnError() = runBlocking<Unit> {
        var relanzada = false

        try {
            llamarApi<Unit> { throw CancellationException("cancelado") }
        } catch (e: CancellationException) {
            relanzada = true
        }

        assertTrue("La cancelación debe relanzarse, no convertirse en Result", relanzada)
    }
}