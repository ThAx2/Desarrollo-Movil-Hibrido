package com.example.miniproyecto02.presentation

import com.example.miniproyecto02.data.Tarea
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val ZONA_UTC: TimeZone = TimeZone.getTimeZone("UTC")

/** El DatePicker de Material 3 devuelve la fecha a medianoche UTC. */
fun formatearFecha(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        .apply { timeZone = ZONA_UTC }
        .format(Date(millis))

/** Indica si la fecha límite ya pasó (comparando solo día/mes/año en hora local). */
fun esVencida(tarea: Tarea): Boolean {
    if (tarea.completada) return false
    val limite = tarea.fechaLimite ?: return false

    val enUtc = Calendar.getInstance(ZONA_UTC).apply { timeInMillis = limite }
    val diaLimite = Calendar.getInstance().apply {
        clear()
        set(
            enUtc.get(Calendar.YEAR),
            enUtc.get(Calendar.MONTH),
            enUtc.get(Calendar.DAY_OF_MONTH)
        )
    }
    val inicioDeHoy = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return diaLimite.before(inicioDeHoy)
}
