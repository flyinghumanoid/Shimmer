package com.flyinghumanoids.shimmer.ui.editor

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flyinghumanoids.shimmer.ui.components.PhotoImage

/**
 * Add or edit an item. For a new item the camera opens immediately, and the category, room
 * and shelf default to whatever was used last, so putting away several things in one spot
 * is: photo, name, Save.
 */
@Composable
fun EditorScreen(
    onDone: () -> Unit,
    viewModel: EditorViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state = viewModel.state
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val locations by viewModel.locations.collectAsStateWithLifecycle()

    var showCamera by rememberSaveable { mutableStateOf(false) }
    var autoOpened by rememberSaveable { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) showCamera = true }

    fun openCamera() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) showCamera = true else permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    LaunchedEffect(Unit) {
        if (viewModel.isNew && !autoOpened) {
            autoOpened = true
            openCamera()
        }
    }

    if (showCamera) {
        BackHandler { showCamera = false }
        CameraCapture(
            newFile = viewModel::newPhotoFile,
            onPhoto = { path ->
                viewModel.addPhoto(path)
                showCamera = false
            },
            onError = { Toast.makeText(context, "Couldn't take the photo", Toast.LENGTH_SHORT).show() },
            onClose = { showCamera = false },
        )
        return
    }

    fun cancel() {
        viewModel.discard()
        onDone()
    }
    BackHandler { cancel() }

    Scaffold { inner ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(inner)
                .consumeWindowInsets(inner)
                .imePadding(),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(onClick = ::cancel) { Text("Cancel") }
                Text(
                    if (viewModel.isNew) "New item" else "Edit item",
                    style = MaterialTheme.typography.titleMedium,
                )
                Button(onClick = { viewModel.save(onDone) }, enabled = viewModel.canSave) { Text("Save") }
            }

            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PhotoRow(
                    photos = state.photos,
                    onAdd = ::openCamera,
                    onRemove = viewModel::removePhoto,
                )

                OutlinedTextField(
                    value = state.name,
                    onValueChange = { v -> viewModel.update { it.copy(name = v) } },
                    label = { Text("What is it?") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                SuggestField(
                    label = "Category",
                    value = state.category,
                    onValueChange = { v -> viewModel.update { it.copy(category = v) } },
                    suggestions = categories.map { it.name },
                )

                SuggestField(
                    label = "Room",
                    value = state.room,
                    onValueChange = { v -> viewModel.update { it.copy(room = v) } },
                    suggestions = locations.map { it.room },
                )

                SuggestField(
                    label = "Where in the room? (shelf, bin, drawer)",
                    value = state.storageUnit,
                    onValueChange = { v -> viewModel.update { it.copy(storageUnit = v) } },
                    suggestions = locations
                        .filter { it.room.equals(state.room.trim(), ignoreCase = true) }
                        .mapNotNull { it.storageUnit },
                )

                OutlinedTextField(
                    value = state.detail,
                    onValueChange = { v -> viewModel.update { it.copy(detail = v) } },
                    label = { Text("More detail (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.quantity,
                    onValueChange = { v ->
                        viewModel.update { it.copy(quantity = v.filter(Char::isDigit).take(5)) }
                    },
                    label = { Text("Quantity") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.tags,
                    onValueChange = { v -> viewModel.update { it.copy(tags = v) } },
                    label = { Text("Tags (comma separated, optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = state.notes,
                    onValueChange = { v -> viewModel.update { it.copy(notes = v) } },
                    label = { Text("Notes (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PhotoRow(
    photos: List<String>,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(photos, key = { it }) { path ->
            Box {
                PhotoImage(path = path, contentDescription = "Item photo", modifier = Modifier.size(104.dp))
                FilledTonalIconButton(
                    onClick = { onRemove(path) },
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(28.dp),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Remove photo", modifier = Modifier.size(16.dp))
                }
            }
        }
        item {
            OutlinedButton(onClick = onAdd, modifier = Modifier.size(104.dp)) {
                Text(if (photos.isEmpty()) "Add photo" else "Another photo")
            }
        }
    }
}

/** Text field with one-tap chips for existing values, so reusing a place is a single tap. */
@Composable
private fun SuggestField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
) {
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        val typed = value.trim()
        val shown = remember(suggestions, typed) {
            suggestions
                .filter { it.isNotBlank() }
                .distinctBy { it.lowercase() }
                .filter { !it.equals(typed, ignoreCase = true) && it.contains(typed, ignoreCase = true) }
                .take(12)
        }
        if (shown.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 8.dp),
            ) {
                items(shown, key = { it }) { s ->
                    AssistChip(onClick = { onValueChange(s) }, label = { Text(s) })
                }
            }
        }
    }
}
