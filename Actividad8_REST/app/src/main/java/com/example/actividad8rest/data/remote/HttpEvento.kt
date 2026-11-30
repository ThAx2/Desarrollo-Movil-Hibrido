package com.example.actividad8rest.data.remote

/**
 * Registro de una petición HTTP observada por el interceptor de OkHttp.
 * Permite documentar en la app el método, la URL, el código de estado,
 * los encabezados relevantes y el cuerpo JSON de la respuesta.
 */
data class HttpEvento(
    val id: Long = System.nanoTime(),
    val metodo: String,
    val url: String,
    val codigo: Int,
    val mensaje: String,
    val duracionMs: Long,
    val contentType: String,
    val cuerpoRespuesta: String,
    val cuerpoEnviado: String = "",
    val momento: Long = System.currentTimeMillis()
) {
    val exitosa: Boolean get() = codigo in 200..299

    val ruta: String get() = url.substringAfter("jsonplaceholder.typicode.com")
}
