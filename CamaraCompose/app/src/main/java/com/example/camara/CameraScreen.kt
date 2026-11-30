package com.example.camara

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import coil.compose.AsyncImage

private fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen() {
    val context = LocalContext.current

    var granted by remember { mutableStateOf(hasCameraPermission(context)) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
    // Se guardan como texto para sobrevivir a rotaciones y a la recreación de la actividad.
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingUri by rememberSaveable { mutableStateOf<String?>(null) }

    // Actualiza el estado al regresar de Ajustes.
    LifecycleResumeEffect(Unit) {
        granted = hasCameraPermission(context)
        if (granted) showSettings = false
        onPauseOrDispose { }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        granted = isGranted
        if (isGranted) {
            showSettings = false
            message = "Permiso concedido. Ya puedes tomar una foto."
        } else {
            val canExplain = context.findActivity()?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    it, Manifest.permission.CAMERA
                )
            } ?: false
            showSettings = !canExplain
            message = if (canExplain) {
                "Permiso denegado. La cámara lo necesita para tomar la foto."
            } else {
                "Permiso denegado. Si ya no aparece el diálogo, actívalo en Ajustes."
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val captured = pendingUri
        pendingUri = null
        if (captured != null) {
            if (success) {
                photoUri?.let { deletePhoto(context, Uri.parse(it)) }
                photoUri = captured
                message = "Foto capturada correctamente."
            } else {
                deletePhoto(context, Uri.parse(captured))
                message = "Captura cancelada."
            }
        }
    }

    fun openCamera() {
        val uri = createPhotoUri(context)
        pendingUri = uri.toString()
        try {
            cameraLauncher.launch(uri)
        } catch (e: ActivityNotFoundException) {
            deletePhoto(context, uri)
            pendingUri = null
            message = "No se encontró una aplicación de cámara."
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Uso de la Cámara") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (granted) "Permiso de cámara: concedido"
                else "Permiso de cámara: no concedido",
                style = MaterialTheme.typography.titleMedium
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (photoUri == null) {
                        Text("Aún no hay ninguna foto")
                    } else {
                        AsyncImage(
                            model = Uri.parse(photoUri),
                            contentDescription = "Fotografía capturada",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            if (message.isNotEmpty()) {
                Text(message, textAlign = TextAlign.Center)
            }

            Button(
                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                enabled = !granted,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Solicitar permiso")
            }

            Button(
                onClick = { openCamera() },
                enabled = granted,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (photoUri == null) "Tomar foto" else "Tomar otra foto")
            }

            if (showSettings && !granted) {
                OutlinedButton(
                    onClick = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Abrir Ajustes")
                }
            }
        }
    }
}
