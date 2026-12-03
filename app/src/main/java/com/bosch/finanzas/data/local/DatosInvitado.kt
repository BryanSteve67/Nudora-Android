package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.remote.BigDecimalSerializer
import com.bosch.finanzas.data.remote.CategoriaResponse
import com.bosch.finanzas.data.remote.TipoCategoria
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.math.BigDecimal
import java.time.Instant
import kotlinx.serialization.Serializable

// Cuenta tal como se guarda en el móvil: sin el saldo, que siempre se calcula al leer.
@Serializable
data class CuentaGuardada(
    val id: Long,
    val nombre: String,
    @Serializable(with = BigDecimalSerializer::class) val saldoInicial: BigDecimal,
    val creadoEn: String
)

// Todo lo que se guarda en el archivo del invitado.
@Serializable
data class DatosInvitado(
    val siguienteId: Long = 1,
    val cuentas: List<CuentaGuardada> = emptyList(),
    val categorias: List<CategoriaResponse> = emptyList(),
    val transacciones: List<TransaccionResponse> = emptyList()
) {
    companion object {
        private val GASTOS = listOf(
            "Alimentación", "Vivienda", "Salud", "Transporte", "Educación",
            "Vestimenta", "Suscripciones", "Ocio", "Otros"
        )
        private val INGRESOS = listOf("Nómina", "Trabajo autónomo", "Inversiones", "Otros")

        // Las mismas 13 categorías que el servidor crea al registrarse, con ids del 1 al 13.
        fun inicial(ahora: String = Instant.now().toString()): DatosInvitado {
            val nombres = GASTOS.map { it to TipoCategoria.GASTO } +
                    INGRESOS.map { it to TipoCategoria.INGRESO }
            val categorias = nombres.mapIndexed { indice, (nombre, tipo) ->
                CategoriaResponse(id = indice + 1L, nombre = nombre, tipo = tipo, creadoEn = ahora)
            }
            return DatosInvitado(siguienteId = categorias.size + 1L, categorias = categorias)
        }
    }
}