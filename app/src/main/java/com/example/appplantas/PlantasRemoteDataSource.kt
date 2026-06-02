package com.example.appplantas

import java.net.HttpURLConnection
import org.json.JSONArray

/**
 * Acceso remoto a la tabla `Plantas` en Supabase.
 *
 * Por ahora devuelve el JSON crudo para que después podamos mapearlo
 * a modelos de UI sin cambiar la capa de red.
 */
@Suppress("unused")
object PlantasRemoteDataSource {

    private const val TABLE_NAME = "Plantas"

    fun openConnection(limit: Int? = null): HttpURLConnection {
        return SupabaseConnection.openGetConnection(TABLE_NAME, limit = limit)
    }

    fun fetchRawJson(limit: Int? = null): String {
        val connection = openConnection(limit)
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (code in 200..299) return body

            throw IllegalStateException(
                "Supabase devolvió HTTP $code al consultar la tabla $TABLE_NAME: $body"
            )
        } finally {
            connection.disconnect()
        }
    }

    fun fetchPlantas(limit: Int? = null): List<Planta> {
        val rawJson = fetchRawJson(limit)
        val array = JSONArray(rawJson)
        return buildList {
            for (index in 0 until array.length()) {
                add(Planta.fromJson(array.getJSONObject(index)))
            }
        }
    }
}



