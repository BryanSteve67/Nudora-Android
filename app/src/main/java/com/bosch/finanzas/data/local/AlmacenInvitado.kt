package com.bosch.finanzas.data.local

import java.io.File
import java.io.IOException
import kotlinx.serialization.json.Json

// Dónde se guardan los datos del invitado. En la app es un archivo; en los tests, la memoria.
interface AlmacenInvitado {
    fun cargar(): DatosInvitado? // null si no hay datos guardados
    fun guardar(datos: DatosInvitado)
    fun borrarTodo()
}

class AlmacenInvitadoArchivo(private val archivo: File) : AlmacenInvitado {

    private val json = Json { ignoreUnknownKeys = true }

    override fun cargar(): DatosInvitado? {
        if (!archivo.exists()) return null
        return try {
            json.decodeFromString(DatosInvitado.serializer(), archivo.readText())
        } catch (e: IOException) {
            throw e // un fallo de lectura no debe borrar nada: se informa del error
        } catch (e: Exception) {
            null // contenido ilegible: se empieza de cero en vez de bloquear la app
        }
    }

    override fun guardar(datos: DatosInvitado) {
        // Se escribe primero en un archivo temporal y después se renombra,
        // para no dejar el archivo a medias si la app se cierra durante el guardado.
        val temporal = archivo.resolveSibling(archivo.name + ".tmp")
        temporal.writeText(json.encodeToString(DatosInvitado.serializer(), datos))
        if (!temporal.renameTo(archivo)) {
            archivo.delete()
            if (!temporal.renameTo(archivo)) throw IOException("No se pudo guardar el archivo del invitado")
        }
    }

    override fun borrarTodo() {
        archivo.delete()
        archivo.resolveSibling(archivo.name + ".tmp").delete()
    }
}