package com.example.archivos

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

enum class Destination(val label: String) {
    INTERNAL("Memoria interna"),
    SD("SDCard / externo"),
    PUBLIC("Documents (público)")
}

/** dir es null cuando el destino no se puede usar; note explica el motivo o el origen. */
data class Resolved(val dir: File?, val note: String)

/** Los permisos de almacenamiento solo tienen efecto en Android 9 (API 28) o anterior. */
fun legacyStorageNeeded(): Boolean = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P

fun hasLegacyPermission(context: Context): Boolean =
    !legacyStorageNeeded() ||
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED

fun resolveDir(context: Context, destination: Destination): Resolved = when (destination) {
    Destination.INTERNAL ->
        Resolved(context.filesDir, "Memoria interna privada de la app")

    Destination.SD -> {
        val dirs = context.getExternalFilesDirs(null).filterNotNull()
        val mounted = dirs.filter { Environment.getExternalStorageState(it) == Environment.MEDIA_MOUNTED }
        val removable = mounted.firstOrNull { Environment.isExternalStorageRemovable(it) }
        when {
            removable != null -> Resolved(removable, "SDCard extraíble detectada")
            mounted.isNotEmpty() -> Resolved(
                mounted.first(),
                "No hay SDCard extraíble; se usa el almacenamiento externo del dispositivo"
            )
            else -> Resolved(null, "Almacenamiento externo no disponible")
        }
    }

    Destination.PUBLIC -> when {
        !legacyStorageNeeded() -> Resolved(
            null,
            "Solo disponible en Android 9 o anterior. En versiones nuevas se usa MediaStore."
        )
        !hasLegacyPermission(context) -> Resolved(null, "Falta el permiso de almacenamiento")
        else -> {
            @Suppress("DEPRECATION")
            val base = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val dir = File(base, "PracticaArchivos")
            if (dir.isDirectory || dir.mkdirs()) Resolved(dir, "Carpeta pública Documents/PracticaArchivos")
            else Resolved(null, "No se pudo crear la carpeta")
        }
    }
}

/** Devuelve un nombre válido con extensión .txt, o null si no es válido. */
fun safeFileName(raw: String): String? {
    val name = raw.trim()
    if (!Regex("[A-Za-z0-9_\\- .]{1,60}").matches(name) || name.startsWith(".")) return null
    return if (name.endsWith(".txt", ignoreCase = true)) name else "$name.txt"
}

/** append = false crea o sobrescribe; append = true agrega al final (modificación). */
fun writeText(dir: File, name: String, text: String, append: Boolean) {
    FileOutputStream(File(dir, name), append).bufferedWriter(Charsets.UTF_8).use { it.write(text) }
}

fun readText(dir: File, name: String): String {
    val file = File(dir, name)
    if (!file.isFile) throw java.io.FileNotFoundException("El archivo $name no existe en esta ubicación")
    return FileInputStream(file).bufferedReader(Charsets.UTF_8).use { it.readText() }
}

fun deleteFile(dir: File, name: String): Boolean = File(dir, name).delete()

fun listTextFiles(dir: File): List<String> =
    dir.listFiles { f -> f.isFile && f.name.endsWith(".txt") }
        ?.map { it.name }?.sorted() ?: emptyList()
