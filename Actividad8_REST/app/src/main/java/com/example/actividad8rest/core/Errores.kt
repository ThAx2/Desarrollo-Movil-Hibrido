package com.example.actividad8rest.core

import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Traduce excepciones técnicas a mensajes claros para la interfaz. */
fun Throwable.mensajeAmigable(): String = when (this) {
    is UnknownHostException -> "Sin conexión a Internet. Revisa tu red e inténtalo de nuevo."
    is SocketTimeoutException -> "La API tardó demasiado en responder. Inténtalo otra vez."
    is HttpException -> "El servidor respondió con HTTP ${code()} ${message()}."
    else -> message ?: "Ocurrió un error inesperado al consultar la API."
}
