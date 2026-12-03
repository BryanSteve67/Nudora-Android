package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.CategoriasFuente
import com.bosch.finanzas.data.remote.CategoriaResponse

// En modo invitado las categorías son fijas: solo se pueden consultar.
class CategoriasLocal(private val base: BaseLocal) : CategoriasFuente {

    override suspend fun listar(): Result<List<CategoriaResponse>> = base.leer { it.categorias }
}