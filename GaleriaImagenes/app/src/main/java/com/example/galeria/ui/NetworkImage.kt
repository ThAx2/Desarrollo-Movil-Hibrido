package com.example.galeria.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import com.example.galeria.R

/**
 * AsyncImage con tres estados visuales: carga, éxito y error.
 * Coil ajusta el tamaño decodificado al espacio en pantalla y cancela
 * la petición cuando el elemento sale de la composición.
 */
@Composable
fun NetworkImage(
    url: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    showRetry: Boolean = false
) {
    var attempt by remember(url) { mutableIntStateOf(0) }
    var state by remember(url) {
        mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty)
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Al cambiar attempt, key() recrea AsyncImage y repite la petición.
        key(attempt) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                placeholder = painterResource(R.drawable.ic_placeholder),
                error = painterResource(R.drawable.ic_error),
                onState = { state = it },
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (state is AsyncImagePainter.State.Loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp
            )
        }

        if (showRetry && state is AsyncImagePainter.State.Error) {
            Button(
                onClick = { attempt++ },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text(stringResource(R.string.reintentar))
            }
        }
    }
}
