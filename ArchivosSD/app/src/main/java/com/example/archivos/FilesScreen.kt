package com.example.archivos

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var destination by rememberSaveable { mutableStateOf(Destination.INTERNAL) }
    var fileName by rememberSaveable { mutableStateOf("nota") }
    var content by rememberSaveable { mutableStateOf("") }
    var output by rememberSaveable { mutableStateOf("") }
    var message by rememberSaveable { mutableStateOf("") }
    var files by remember { mutableStateOf<List<String>>(emptyList()) }
    var permissionGranted by remember { mutableStateOf(hasLegacyPermission(context)) }
    var refreshKey by remember { mutableStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        permissionGranted = hasLegacyPermission(context)
        message = if (permissionGranted) "Permiso de almacenamiento concedido."
        else "Permiso denegado: la carpeta pública Documents no está disponible."
        refreshKey++
    }

    val resolved = resolveDir(context, destination)

    // Actualiza la lista de archivos al cambiar de destino o tras una operación.
    LaunchedEffect(destination, permissionGranted, refreshKey) {
        files = withContext(Dispatchers.IO) {
            resolveDir(context, destination).dir?.let(::listTextFiles) ?: emptyList()
        }
    }

    /** Ejecuta una operación de archivo fuera del hilo principal y muestra el resultado. */
    fun run(action: (dir: java.io.File, name: String) -> String) {
        val name = safeFileName(fileName)
        if (name == null) {
            message = "Nombre inválido: usa letras, números, espacios, punto, guion o guion bajo."
            return
        }
        scope.launch {
            message = withContext(Dispatchers.IO) {
                runCatching {
                    val r = resolveDir(context, destination)
                    val dir = r.dir ?: error(r.note)
                    action(dir, name)
                }.getOrElse { "Error: ${it.message}" }
            }
            refreshKey++
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Archivos y SDCard") }) }) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Ubicación de destino", style = MaterialTheme.typography.titleMedium)
            Destination.entries.forEach { option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = destination == option,
                            role = Role.RadioButton,
                            onClick = { destination = option }
                        )
                ) {
                    RadioButton(selected = destination == option, onClick = null)
                    Text(option.label, modifier = Modifier.padding(start = 8.dp))
                }
            }

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(resolved.note, style = MaterialTheme.typography.bodyMedium)
                    resolved.dir?.let {
                        Text(it.absolutePath, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (legacyStorageNeeded()) {
                Text(
                    if (permissionGranted) "Permiso de almacenamiento: concedido"
                    else "Permiso de almacenamiento: no concedido"
                )
                if (!permissionGranted) {
                    OutlinedButton(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.READ_EXTERNAL_STORAGE,
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Solicitar permiso") }
                }
            } else {
                Text(
                    "Android 10 o superior: las carpetas de la app no requieren permisos.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            OutlinedTextField(
                value = fileName,
                onValueChange = { fileName = it },
                label = { Text("Nombre del archivo (.txt)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Texto a guardar") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        run { dir, name ->
                            writeText(dir, name, content, append = false)
                            "Archivo guardado: $name"
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Guardar") }
                Button(
                    onClick = {
                        run { dir, name ->
                            writeText(dir, name, content + "\n", append = true)
                            "Texto agregado a: $name"
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Agregar") }
                Button(
                    onClick = {
                        run { dir, name ->
                            output = readText(dir, name)
                            "Archivo leído: $name"
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Leer") }
            }
            OutlinedButton(
                onClick = {
                    run { dir, name ->
                        if (deleteFile(dir, name)) "Archivo eliminado: $name"
                        else "No se pudo eliminar $name"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Eliminar archivo") }

            if (message.isNotEmpty()) Text(message, style = MaterialTheme.typography.bodyMedium)

            Text("Contenido leído", style = MaterialTheme.typography.titleMedium)
            Card(Modifier.fillMaxWidth()) {
                Text(
                    text = output.ifEmpty { "(vacío)" },
                    modifier = Modifier.padding(12.dp)
                )
            }

            Text("Archivos en esta ubicación", style = MaterialTheme.typography.titleMedium)
            if (files.isEmpty()) Text("(ninguno)")
            files.forEach { Text("• $it") }
        }
    }
}
