package com.bosch.finanzas.data

import com.bosch.finanzas.data.remote.ApiService
import com.bosch.finanzas.data.remote.CategoriaRequest
import com.bosch.finanzas.data.remote.CategoriaResponse
import com.bosch.finanzas.data.remote.RenombrarCategoriaRequest
import com.bosch.finanzas.data.remote.RetrofitClient
import com.bosch.finanzas.data.remote.TipoCategoria

class CategoriasRepository(
    private val api: ApiService = RetrofitClient.apiService
) : CategoriasFuente {

    // Sin filtro: devuelve las categorías de ingreso y de gasto del usuario.
    override
    suspend fun listar(): Result<List<CategoriaResponse>> = llamarApi { api.categorias(null) }

    suspend fun crear(nombre: String, tipo: TipoCategoria): Result<CategoriaResponse> = llamarApi(
        mapOf(409 to "Ya tienes una categoría de ese tipo con ese nombre")
    ) {
        api.crearCategoria(CategoriaRequest(nombre.trim(), tipo))
    }

    suspend fun renombrar(id: Long, nombre: String): Result<CategoriaResponse> = llamarApi(
        mapOf(
            404 to "Esa categoría ya no existe",
            409 to "Ya tienes una categoría de ese tipo con ese nombre"
        )
    ) {
        api.renombrarCategoria(id, RenombrarCategoriaRequest(nombre.trim()))
    }

    suspend fun borrar(id: Long): Result<Unit> = llamarApi(
        mapOf(
            404 to "Esa categoría ya no existe",
            409 to "No se puede eliminar: la categoría tiene transacciones. " +
                    "Cambia antes la categoría de esas transacciones."
        )
    ) {
        api.borrarCategoria(id)
    }
}