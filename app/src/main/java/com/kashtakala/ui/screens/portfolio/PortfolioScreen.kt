package com.kashtakala.ui.screens.portfolio

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.kashtakala.database.PortfolioWithPhotos
import com.kashtakala.di.AppViewModelFactory
import com.kashtakala.di.LocalAppContainer
import com.kashtakala.ui.components.ShimmerPlaceholder
import com.kashtakala.utils.kashtaWindowSizeClass
import com.kashtakala.utils.portfolioColumnCount
import com.kashtakala.viewmodel.PortfolioViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PortfolioRoute() {
    val vm: PortfolioViewModel = viewModel(factory = AppViewModelFactory(LocalAppContainer.current))
    val bundles by vm.projects.collectAsStateWithLifecycle()
    PortfolioScreen(
        entries = bundles,
        onAddProject = vm::addProject,
        onDeleteProject = vm::delete,
    )
}

@Composable
private fun PortfolioScreen(
    entries: List<PortfolioWithPhotos>,
    onAddProject: (String, String, Long, List<String>) -> Unit,
    onDeleteProject: (String) -> Unit,
) {
    val tiles =
        remember(entries) {
            entries.flatMap { bundle ->
                bundle.photos.mapIndexed { index, photo ->
                    PortfolioTile("${bundle.project.id}_${photo.id}_${index}", bundle, photo.uriStr)
                }
            }
        }

    val window = kashtaWindowSizeClass()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.secondary,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add completed project")
            }
        },
    ) { padding ->
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(portfolioColumnCount(window.widthSizeClass)),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 120.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalItemSpacing = 12.dp,
        ) {
            items(items = tiles, key = { it.key }) { tile ->
                MasonryCard(tile = tile, onDeleteProject = onDeleteProject)
            }
        }
    }

    if (showDialog) {
        NewProjectDialog(
            onDismiss = { showDialog = false },
            onSubmit = { title, notes, epoch, uris ->
                if (title.isNotBlank() && uris.isNotEmpty()) {
                    onAddProject(title.trim(), notes, epoch, uris)
                    showDialog = false
                }
            },
        )
    }
}

private data class PortfolioTile(
    val key: String,
    val bundle: PortfolioWithPhotos,
    val uri: String,
)

@Composable
private fun MasonryCard(tile: PortfolioTile, onDeleteProject: (String) -> Unit) {
    val proj = tile.bundle.project
    val ratio = if (proj.title.hashCode() % 2 == 0) 0.78f else 1.05f
    Card(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
    ) {
        Column {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(tile.uri).crossfade(700).build(),
                contentDescription = proj.title,
                loading = {
                    ShimmerPlaceholder(Modifier.aspectRatio(ratio))
                },
                error = {
                    ShimmerPlaceholder(Modifier.aspectRatio(ratio), baseAlpha = 0.09f)
                },
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Crop,
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(proj.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onDeleteProject(proj.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, tint = MaterialTheme.colorScheme.error, contentDescription = null)
                    }
                }
                Text(
                    text = proj.customerNotes.ifBlank { "Documented fabrication from your workshop floor." },
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Completed · ${fmtDate(proj.completedAtEpoch)}",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
    }
}

private fun fmtDate(epoch: Long): String =
    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(epoch))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewProjectDialog(
    onDismiss: () -> Unit,
    onSubmit: (title: String, notes: String, epoch: Long, uris: List<String>) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var uris by remember { mutableStateOf(listOf<String>()) }
    val pickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickMultipleVisualMedia(),
            onResult = { list -> uris = list.map { it.toString() } },
        )

    var pickedMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDate by remember { mutableStateOf(false) }
    val datePickerState =
        rememberDatePickerState(initialSelectedDateMillis = pickedMillis)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && uris.isNotEmpty(),
                onClick = {
                    onSubmit(title, notes, pickedMillis, uris)
                },
            ) {
                Text("Save project")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Archive build story") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project title") },
                    singleLine = true,
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Client / narrative") },
                    minLines = 2,
                    maxLines = 4,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            pickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                    ) { Text("Photos (${uris.size})") }
                    TextButton(onClick = { showDate = true }) { Text("Date") }
                }
            }
        },
    )

    if (showDate) {
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { pickedMillis = it }
                        showDate = false
                    },
                ) { Text("Choose") }
            },
            dismissButton = {
                TextButton(onClick = { showDate = false }) { Text("Skip") }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
