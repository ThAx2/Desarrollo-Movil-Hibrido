package com.example.actividad8rest.data.remote

import com.example.actividad8rest.core.HttpMonitor
import com.example.actividad8rest.core.comoJsonLegible
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer

/**
 * Interceptor que registra cada petición/respuesta para la pantalla de diagnóstico.
 * Captura método, URL, código de estado, encabezado Content-Type, duración y cuerpos.
 */
class MonitoringInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val inicio = System.currentTimeMillis()
        val response = chain.proceed(request)
        val duracion = System.currentTimeMillis() - inicio

        val cuerpoRespuesta = runCatching {
            response.peekBody(MAX_CUERPO).string().comoJsonLegible()
        }.getOrDefault("")

        val cuerpoEnviado = runCatching {
            val buffer = Buffer()
            request.body?.writeTo(buffer)
            buffer.readUtf8().take(MAX_CUERPO.toInt())
        }.getOrDefault("")

        HttpMonitor.registrar(
            HttpEvento(
                metodo = request.method,
                url = request.url.toString(),
                codigo = response.code,
                mensaje = response.message,
                duracionMs = duracion,
                contentType = response.header("Content-Type").orEmpty(),
                cuerpoRespuesta = cuerpoRespuesta,
                cuerpoEnviado = cuerpoEnviado
            )
        )

        return response
    }

    private companion object {
        const val MAX_CUERPO = 300_000L
    }
}
