package com.example.galeria.data

data class Photo(
    val id: Int,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val fullUrl: String
)

object PhotoRepository {

    private val titles = listOf(
        "Amanecer", "Montaña", "Bosque", "Costa", "Ciudad", "Desierto",
        "Lago", "Sendero", "Atardecer", "Cascada", "Pradera", "Puerto"
    )

    // Picsum entrega fotografías de muestra; la misma semilla devuelve la misma foto.
    // Los títulos son etiquetas de ejemplo y no describen el contenido de cada foto.
    private val samples: List<Photo> = List(60) { index ->
        val id = index + 1
        Photo(
            id = id,
            title = "${titles[index % titles.size]} $id",
            description = "Fotografía de muestra número $id de la galería.",
            thumbnailUrl = "https://picsum.photos/seed/galeria$id/400/400",
            fullUrl = "https://picsum.photos/seed/galeria$id/1200/1200"
        )
    }

    // Elemento con URL inválida, a propósito, para demostrar el manejo de errores.
    private val broken = Photo(
        id = 0,
        title = "Prueba de error",
        description = "URL inválida usada para comprobar el estado de error.",
        thumbnailUrl = "https://picsum.photos/ruta-que-no-existe",
        fullUrl = "https://picsum.photos/ruta-que-no-existe"
    )

    val photos: List<Photo> = samples.take(5) + broken + samples.drop(5)

    fun findById(id: Int): Photo? = photos.firstOrNull { it.id == id }
}
