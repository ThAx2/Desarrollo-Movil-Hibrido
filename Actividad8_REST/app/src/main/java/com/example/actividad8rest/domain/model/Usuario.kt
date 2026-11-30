package com.example.actividad8rest.domain.model

/** Usuario con dos objetos anidados: dirección (con geo) y empresa. */
data class Usuario(
    val id: Int,
    val nombre: String,
    val usuario: String,
    val correo: String,
    val telefono: String,
    val sitioWeb: String,
    val direccion: Direccion,
    val empresa: Empresa
) {
    /** Campo derivado: el correo alimenta la URL del avatar remoto. */
    val avatarUrl: String
        get() = "https://i.pravatar.cc/160?u=$correo"
}

data class Direccion(
    val calle: String,
    val suite: String,
    val ciudad: String,
    val codigoPostal: String,
    val latitud: String,
    val longitud: String
) {
    val lineaPrincipal: String get() = "$calle, $suite"
    val lineaCiudad: String get() = "$ciudad, CP $codigoPostal"
    val coordenadas: String get() = "lat $latitud · lng $longitud"
}

data class Empresa(
    val nombre: String,
    val eslogan: String,
    val actividades: String
)
