package com.example.galeria.ui

import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.galeria.data.PhotoRepository

/**
 * Controla la navegación entre la cuadrícula y el detalle.
 * gridState vive aquí para conservar la posición del scroll al regresar.
 */
@Composable
fun GalleryApp() {
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val gridState = rememberLazyGridState()
    val selected = selectedId?.let(PhotoRepository::findById)

    if (selected == null) {
        GalleryScreen(
            photos = PhotoRepository.photos,
            gridState = gridState,
            onPhotoClick = { selectedId = it.id }
        )
    } else {
        DetailScreen(photo = selected, onBack = { selectedId = null })
    }
}
