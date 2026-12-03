package com.bosch.finanzas.data.local

import com.bosch.finanzas.data.remote.TipoCategoria
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoriasLocalTest {

    @Test
    fun hayLas13CategoriasInicialesYOtrosExisteEnLosDosTipos() = runBlocking<Unit> {
        val categorias = CategoriasLocal(BaseLocal(AlmacenEnMemoria())).listar().getOrThrow()

        assertEquals(13, categorias.size)
        assertEquals(9, categorias.count { it.tipo == TipoCategoria.GASTO })
        assertEquals(4, categorias.count { it.tipo == TipoCategoria.INGRESO })

        val otros = categorias.filter { it.nombre == "Otros" }
        assertEquals(2, otros.size)
        assertEquals(2, otros.map { it.id }.distinct().size)
    }
}