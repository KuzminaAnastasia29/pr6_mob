package ua.kpi.smartgrid.pr6.pz23

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import ua.kpi.smartgrid.pr6.DisplayFor
import ua.kpi.smartgrid.pr6.DisplayModeSelector
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class SmartGridFileItem(
    val id: Long = System.nanoTime(),
    val type: String, // "Фото" або "Документ"
    val uri: Uri,
    val addedDate: Long = System.currentTimeMillis(),
    val name: String
)

@Composable
fun Pz23Screen() {
    var mode by remember { mutableStateOf(DisplayFor.BASIC_LEVEL) }
    Column(modifier = Modifier.fillMaxSize()) {
        DisplayModeSelector(selected = mode, onSelectedChange = { mode = it })
        HorizontalDivider()
        when (mode) {
            DisplayFor.BASIC_LEVEL -> Pz23Basic()
            DisplayFor.MIDDLE_LEVEL -> Pz23Medium()
            DisplayFor.ADVANCED_LEVEL -> Pz23Advanced()
        }
    }
}

@Composable
private fun Pz23Basic() {
    var imageUris by remember { mutableStateOf(emptyList<Uri>()) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { imageUris = imageUris + it }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Базовий: Фотографії підстанцій Smart Grid", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { launcher.launch("image/*") }) {
            Text("Додати фото об'єкта")
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(imageUris) { uri ->
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = "Фото об'єкта Smart Grid",
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
private fun Pz23Medium() {
    val context = LocalContext.current
    var files by remember { mutableStateOf(emptyList<SmartGridFileItem>()) }
    var filter by remember { mutableStateOf("Всі") }
    var previewPhoto by remember { mutableStateOf<Uri?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    val imageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { files = files + SmartGridFileItem(type = "Фото", uri = it, name = resolveFileName(context, it)) }
    }
    val docLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { files = files + SmartGridFileItem(type = "Документ", uri = it, name = resolveFileName(context, it)) }
    }

    val filtered = files.filter { filter == "Всі" || it.type == filter }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Середній: Фото та документи з фільтрацією", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { imageLauncher.launch("image/*") }) { Text("Додати фото") }
            Button(onClick = { docLauncher.launch("*/*") }) { Text("Додати документ") }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Всі", "Фото", "Документ").forEach { item ->
                FilterChip(
                    selected = filter == item,
                    onClick = { filter = item },
                    label = { Text(item) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(filtered, key = { it.id }) { file ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (file.type == "Фото") previewPhoto = file.uri
                            else openDocumentSafely(context, file.uri)
                        }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.name, style = MaterialTheme.typography.titleSmall)
                            Text(file.type, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(dateFormat.format(Date(file.addedDate)), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    previewPhoto?.let { uri ->
        Dialog(onDismissRequest = { previewPhoto = null }) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black).clickable { previewPhoto = null },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

@Composable
private fun Pz23Advanced() {
    val context = LocalContext.current
    var files by remember { mutableStateOf(emptyList<SmartGridFileItem>()) }
    var sortOption by remember { mutableStateOf("Дата") }
    var fileToRename by remember { mutableStateOf<SmartGridFileItem?>(null) }
    var newName by remember { mutableStateOf("") }
    var galleryPhoto by remember { mutableStateOf<Uri?>(null) }

    val imageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { files = files + SmartGridFileItem(type = "Фото", uri = it, name = resolveFileName(context, it)) }
    }
    val docLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { files = files + SmartGridFileItem(type = "Документ", uri = it, name = resolveFileName(context, it)) }
    }

    val sortedFiles = when (sortOption) {
        "Тип" -> files.sortedBy { it.type }
        else -> files.sortedByDescending { it.addedDate }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Просунутий: Сортування та редагування файлів", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { imageLauncher.launch("image/*") }) { Text("Додати фото") }
            Button(onClick = { docLauncher.launch("*/*") }) { Text("Додати документ") }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Дата", "Тип").forEach { option ->
                FilterChip(
                    selected = sortOption == option,
                    onClick = { sortOption = option },
                    label = { Text("Сорт: $option") }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sortedFiles, key = { it.id }) { file ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (file.type == "Фото") {
                            Image(
                                painter = rememberAsyncImagePainter(file.uri),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clickable { galleryPhoto = file.uri },
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    if (file.type == "Фото") galleryPhoto = file.uri
                                    else openDocumentSafely(context, file.uri)
                                }
                        ) {
                            Text(file.name, style = MaterialTheme.typography.titleSmall)
                            Text(file.type, style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedButton(onClick = {
                            fileToRename = file
                            newName = file.name
                        }) { Text("Редаг.") }
                    }
                }
            }
        }
    }

    galleryPhoto?.let { uri ->
        Dialog(onDismissRequest = { galleryPhoto = null }) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black).clickable { galleryPhoto = null },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = rememberAsyncImagePainter(uri),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }

    fileToRename?.let { target ->
        AlertDialog(
            onDismissRequest = { fileToRename = null },
            title = { Text("Редагувати назву") },
            text = {
                OutlinedTextField(value = newName, onValueChange = { newName = it }, singleLine = true)
            },
            confirmButton = {
                Button(onClick = {
                    if (newName.isNotBlank()) {
                        files = files.map { if (it.id == target.id) it.copy(name = newName) else it }
                    }
                    fileToRename = null
                }) { Text("Зберегти") }
            },
            dismissButton = {
                TextButton(onClick = { fileToRename = null }) { Text("Скасувати") }
            }
        )
    }
}

private fun resolveFileName(context: Context, uri: Uri): String {
    var name: String? = null
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx != -1) name = cursor.getString(idx)
        }
    }
    return name ?: uri.lastPathSegment ?: "Файл"
}

private fun openDocumentSafely(context: Context, uri: Uri) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, context.contentResolver.getType(uri) ?: "*/*")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "Немає застосунку для відкриття документа", Toast.LENGTH_SHORT).show()
    }
}