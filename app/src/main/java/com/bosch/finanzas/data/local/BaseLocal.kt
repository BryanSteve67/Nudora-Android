package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.ApiException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

// Núcleo compartido por las tres fuentes locales: guarda los datos en memoria,
// los sincroniza con el almacén y garantiza que dos operaciones no se pisen.
class BaseLocal(private val almacen: AlmacenInvitado) {

    private val mutex = Mutex()
    private var cache: DatosInvitado? = null

    // Lee sin modificar nada.
    suspend fun <T> leer(bloque: (DatosInvitado) -> T): Result<T> = ejecutar {
        bloque(cargados())
    }

    // El bloque devuelve los datos nuevos y el resultado. Solo se guardan si el bloque no falla.
    suspend fun <T> modificar(bloque: (DatosInvitado) -> Pair<DatosInvitado, T>): Result<T> = ejecutar {
        val (nuevos, resultado) = bloque(cargados())
        almacen.guardar(nuevos)
        cache = nuevos
        resultado
    }

    suspend fun borrarTodo() {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                almacen.borrarTodo()
                cache = null
            }
        }
    }

    private suspend fun <T> ejecutar(bloque: () -> T): Result<T> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                Result.success(bloque())
            } catch (e: ApiException) {
                Result.failure(e)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(ApiException("No se pudieron leer o guardar los datos del invitado"))
            }
        }
    }

    // Se leen del almacén solo la primera vez; si no hay datos, se parte de las categorías iniciales.
    private fun cargados(): DatosInvitado =
        cache ?: (almacen.cargar() ?: DatosInvitado.inicial()).also { cache = it }
}