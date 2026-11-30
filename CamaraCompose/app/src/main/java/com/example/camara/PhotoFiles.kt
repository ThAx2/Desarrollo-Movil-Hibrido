package com.example.camara

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** Crea un archivo vacío en la caché privada y devuelve su URI segura. */
fun createPhotoUri(context: Context): Uri {
    val directory = File(context.cacheDir, "photos").apply { mkdirs() }
    val file = File.createTempFile("foto_", ".jpg", directory)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

/** Elimina un archivo que ya no se usa (foto cancelada o reemplazada). */
fun deletePhoto(context: Context, uri: Uri) {
    context.contentResolver.delete(uri, null, null)
}
