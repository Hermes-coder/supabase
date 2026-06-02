package com.example.appplantas

import android.net.Uri
import java.net.HttpURLConnection
import java.net.URL

/**
 * Punto central de conexión con Supabase.
 *
 * Por ahora solo expone la URL base y las cabeceras correctas para que,
 * en el siguiente paso, podamos leer tablas de forma segura usando la clave anon.
 */
@Suppress("unused")
object SupabaseConnection {

    private const val SUPABASE_URL = "https://dsyejkmygnxiboxjdqio.supabase.co"
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImRzeWVqa215Z254aWJveGpkcWlvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODAyNzMwNjUsImV4cCI6MjA5NTg0OTA2NX0.zxMv3cfD9SxVWrsm-JHuFtHHLV1DQztREDWQga66C-U"

    val baseUrl: String
        get() = SUPABASE_URL.trimEnd('/')

    private val anonKey: String
        get() = SUPABASE_ANON_KEY

    fun isConfigured(): Boolean = baseUrl.isNotBlank() && anonKey.isNotBlank()

    fun tableUrl(tableName: String, select: String = "*", limit: Int? = null): URL {
        val cleanedTable = tableName.trim().removePrefix("/").removeSuffix("/")
        require(cleanedTable.isNotEmpty()) { "tableName no puede estar vacío" }

        val uriBuilder = Uri.parse("$baseUrl/rest/v1/$cleanedTable").buildUpon()
            .appendQueryParameter("select", select)

        if (limit != null) {
            uriBuilder.appendQueryParameter("limit", limit.toString())
        }

        return URL(uriBuilder.build().toString())
    }

    fun openGetConnection(tableName: String, select: String = "*", limit: Int? = null): HttpURLConnection {
        val connection = tableUrl(tableName, select, limit).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.setRequestProperty("apikey", anonKey)
        connection.setRequestProperty("Authorization", "Bearer $anonKey")
        connection.setRequestProperty("Accept", "application/json")
        connection.connectTimeout = 15_000
        connection.readTimeout = 15_000
        return connection
    }
}

