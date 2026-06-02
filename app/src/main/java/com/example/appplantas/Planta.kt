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
            nombreCientifico = json.optStringOrNull("nombre_cientifico"),
            nombreComun = json.optStringOrNull("nombre_comun"),
            familia = json.optStringOrNull("familia"),
            origen = json.optStringOrNull("origen"),
            manejo = json.optStringOrNull("manejo"),
            formaDeVida = json.optStringOrNull("forma_de_vida"),
            habitat = json.optStringOrNull("habitat"),
            categoria1 = json.optStringOrNull("categoria_1"),
            categoria2 = json.optStringOrNull("categoria_2"),
            categoria3 = json.optStringOrNull("categoria_3"),
            categoria4 = json.optStringOrNull("categoria_4"),
            categoria5 = json.optStringOrNull("categoria_5"),
            categoria6 = json.optStringOrNull("categoria_6"),
            categoria7 = json.optStringOrNull("categoria_7"),
            categoria8 = json.optStringOrNull("categoria_8"),
            categoria9 = json.optStringOrNull("categoria_9"),
            categoria10 = json.optStringOrNull("categoria_10"),
            categoria11 = json.optStringOrNull("categoria_11")
        )
    }
}

private fun JSONObject.optStringOrNull(name: String): String? {
    if (!has(name) || isNull(name)) return null
    return optString(name).takeIf { it.isNotBlank() }
}

