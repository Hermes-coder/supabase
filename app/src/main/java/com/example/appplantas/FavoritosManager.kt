package com.example.appplantas

import android.content.Context
import android.content.SharedPreferences

/**
 * Gestor de favoritos usando SharedPreferences.
 * Guarda IDs de plantas marcadas como favoritas.
 */
class FavoritosManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("plantas_favoritos", Context.MODE_PRIVATE)

    fun agregarFavorito(plantaId: String) {
        val favoritos = obtenerFavoritos().toMutableSet()
        favoritos.add(plantaId)
        prefs.edit().putStringSet("favoritos", favoritos).apply()
    }

    fun removerFavorito(plantaId: String) {
        val favoritos = obtenerFavoritos().toMutableSet()
        favoritos.remove(plantaId)
        prefs.edit().putStringSet("favoritos", favoritos).apply()
    }

    fun esFavorito(plantaId: String): Boolean =
        obtenerFavoritos().contains(plantaId)

    fun obtenerFavoritos(): Set<String> =
        prefs.getStringSet("favoritos", emptySet()) ?: emptySet()

    fun limpiarFavoritos() {
        prefs.edit().remove("favoritos").apply()
    }
}

