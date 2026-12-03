package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.ApiException
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

// Almacén de mentira: guarda en memoria y cuenta cuántas veces se guardó.
class AlmacenEnMemoria : AlmacenInvitado {
    var datos: DatosInvitado? = null
    var veces = 0

    override fun cargar(): DatosInvitado? = datos

    override fun guardar(datos: DatosInvitado) {
        this.datos = datos
        veces++
    }

    override fun borrarTodo() {
        datos = null
    }
}

// Se compara con compareTo: BigDecimal("30.5") y BigDecimal("30.50") no son "equals".
fun assertImporte(esperado: String, real: BigDecimal) {
    assertEquals("Esperado $esperado y real $real", 0, BigDecimal(esperado).compareTo(real))
}

// Comprueba que el resultado es un fallo con ese código HTTP y devuelve el error.
fun <T> Result<T>.fallo(codigoEsperado: Int): ApiException {
    val error = exceptionOrNull()
    assertTrue("Se esperaba un fallo $codigoEsperado y fue: $this", error is ApiException)
    val api = error as ApiException
    assertEquals(codigoEsperado, api.codigoHttp)
    return api
}