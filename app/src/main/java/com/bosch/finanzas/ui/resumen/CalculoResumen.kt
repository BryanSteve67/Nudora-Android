package com.bosch.finanzas.ui.resumen

import com.bosch.finanzas.data.remote.TipoCategoria
import com.bosch.finanzas.data.remote.TransaccionResponse
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

// Total de una categoría en el mes y su proporción (de 0 a 1) sobre el total de su tipo.
data class ResumenCategoria(
    val categoriaId: Long,
    val nombre: String,
    val total: BigDecimal,
    val proporcion: BigDecimal
)

data class ResumenMes(
    val mes: YearMonth,
    val ingresos: BigDecimal,
    val gastos: BigDecimal,
    val gastosPorCategoria: List<ResumenCategoria>,
    val ingresosPorCategoria: List<ResumenCategoria>,
    val numTransacciones: Int
) {
    // Balance del mes: no incluye el saldo inicial de las cuentas.
    val balance: BigDecimal get() = ingresos - gastos
}

// Función pura: no usa red ni interfaz, así que se puede probar con un test unitario.
fun calcularResumen(transacciones: List<TransaccionResponse>, mes: YearMonth): ResumenMes {
    val delMes = transacciones.filter { YearMonth.from(it.fecha) == mes }
    val ingresos = delMes.filter { it.tipo == TipoCategoria.INGRESO }
    val gastos = delMes.filter { it.tipo == TipoCategoria.GASTO }

    val totalIngresos = ingresos.sumarImportes()
    val totalGastos = gastos.sumarImportes()

    return ResumenMes(
        mes = mes,
        ingresos = totalIngresos,
        gastos = totalGastos,
        gastosPorCategoria = agruparPorCategoria(gastos, totalGastos),
        ingresosPorCategoria = agruparPorCategoria(ingresos, totalIngresos),
        numTransacciones = delMes.size
    )
}

private fun List<TransaccionResponse>.sumarImportes(): BigDecimal =
    fold(BigDecimal.ZERO) { acumulado, t -> acumulado + t.importe }

// Se agrupa por id (no por nombre) y se ordena de mayor a menor importe.
private fun agruparPorCategoria(
    transacciones: List<TransaccionResponse>,
    totalDelTipo: BigDecimal
): List<ResumenCategoria> =
    transacciones
        .groupBy { it.categoriaId }
        .map { (categoriaId, elementos) ->
            val total = elementos.sumarImportes()
            ResumenCategoria(
                categoriaId = categoriaId,
                nombre = elementos.first().categoriaNombre,
                total = total,
                // Si el total del tipo es cero se evita dividir por cero.
                proporcion = if (totalDelTipo.signum() == 0) {
                    BigDecimal.ZERO
                } else {
                    total.divide(totalDelTipo, 4, RoundingMode.HALF_UP)
                }
            )
        }
        .sortedByDescending { it.total }