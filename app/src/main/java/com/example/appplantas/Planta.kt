package com.example.appplantas

import org.json.JSONObject

data class Planta(
    val nombreCientifico: String? = null,
    val nombreComun: String? = null,
    val familia: String? = null,
    val origen: String? = null,
    val manejo: String? = null,
    val formaDeVida: String? = null,
    val habitat: String? = null,
    val descripcionUso: String? = null,
    val imagenUrl: String? = null,
    val categoria1: String? = null,
    val categoria2: String? = null,
    val categoria3: String? = null,
    val categoria4: String? = null,
    val categoria5: String? = null,
    val categoria6: String? = null,
    val categoria7: String? = null,
    val categoria8: String? = null,
    val categoria9: String? = null,
    val categoria10: String? = null,
    val categoria11: String? = null
) {
    companion object {
        fun fromJson(json: JSONObject): Planta = Planta(
            nombreCientifico = json.optString("nombre_cientifico", null),
            nombreComun = json.optString("nombre_comun", null),
            familia = json.optString("familia", null),
            origen = json.optString("origen", null),
            manejo = json.optString("manejo", null),
            formaDeVida = json.optString("forma_de_vida", null),
            habitat = json.optString("habitat", null),
            descripcionUso = json.optString("descripcion_uso", null),
            imagenUrl = json.optString("imagen_url", null),
            categoria1 = json.optString("categoria_1", null),
            categoria2 = json.optString("categoria_2", null),
            categoria3 = json.optString("categoria_3", null),
            categoria4 = json.optString("categoria_4", null),
            categoria5 = json.optString("categoria_5", null),
            categoria6 = json.optString("categoria_6", null),
            categoria7 = json.optString("categoria_7", null),
            categoria8 = json.optString("categoria_8", null),
            categoria9 = json.optString("categoria_9", null),
            categoria10 = json.optString("categoria_10", null),
            categoria11 = json.optString("categoria_11", null)
        )
    }
}