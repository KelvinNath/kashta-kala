package com.kashtakala.ui.screens.estimator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kashtakala.di.LocalAppContainer
import com.kashtakala.di.estimatorViewModelFactory
import com.kashtakala.model.WoodType
import com.kashtakala.utils.formatInr
import com.kashtakala.viewmodel.EstimatorUiState
import com.kashtakala.viewmodel.EstimatorViewModel
import kotlinx.coroutines.delay

@Composable
fun EstimatorRoute(prefillToken: String) {
    val container = LocalAppContainer.current
    val vm =
        viewModel<EstimatorViewModel>(
            factory = estimatorViewModelFactory(prefillToken, container),
        )
    val state by vm.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.toast) {
        if (state.toast != null) {
            delay(2600)
            vm.clearToast()
        }
    }
    EstimatorScreen(state = state, actions = vm)
}

@Composable
private fun EstimatorScreen(state: EstimatorUiState, actions: EstimatorViewModel) {
    var showDialog by remember { mutableStateOf(false) }

    Surface(color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 120.dp),
        ) {
            item {
                Text(text = "Material estimator", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Live pricing reacts to edits — validate with your supplier quotations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            item {
                if (state.prefillLabel != null) {
                    PrefillRibbon(state.prefillLabel!!)
                    Spacer(Modifier.height(8.dp))
                }
                MeasurementCard(state = state, actions = actions)
            }

            item {
                TimberDropdown(state = state, actions = actions)
            }

            item {
                ResultDeck(state)
                state.fieldError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            item {
                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.result != null,
                    contentPadding = PaddingValues(top = 14.dp, bottom = 14.dp),
                ) {
                    Text("Archive workshop quote")
                }
            }

            item {
                AnimatedVisibility(visible = state.toast != null) {
                    OutlinedCard(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(text = state.toast.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        QuoteSaveDialog(
            onDismiss = { showDialog = false },
            onConfirm = { customer, label ->
                actions.attemptSaveQuote(customerName = customer, furnitureLabel = label)
                showDialog = false
            },
        )
    }
}

@Composable
private fun PrefillRibbon(text: String) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp)) {
            Icon(Icons.Rounded.Calculate, tint = MaterialTheme.colorScheme.secondary, contentDescription = null)
            Column(Modifier.padding(start = 12.dp)) {
                Text("Catalogue-aligned dimensions", style = MaterialTheme.typography.titleSmall)
                Text(text = text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun MeasurementCard(state: EstimatorUiState, actions: EstimatorViewModel) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = "Workpiece dimensions", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = state.lengthCm,
                onValueChange = actions::updateLength,
                label = { Text("Length (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = state.widthCm,
                onValueChange = actions::updateWidth,
                label = { Text("Width (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = state.heightCm,
                onValueChange = actions::updateHeight,
                label = { Text("Height (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
    }
}

@Composable
private fun TimberDropdown(state: EstimatorUiState, actions: EstimatorViewModel) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(text = "Timber substrate", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Selected: ${state.wood.displayName}",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Species", style = MaterialTheme.typography.labelLarge)
                RowChips(selected = state.wood, onSelect = actions::updateWood)
            }
        }
    }
}

@Composable
private fun RowChips(selected: WoodType, onSelect: (WoodType) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        WoodType.entries.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { wt ->
                    FilterChip(
                        selected = wt == selected,
                        onClick = { onSelect(wt) },
                        label = {
                            Text(
                                wt.displayName
                                    .split(" ")
                                    .firstOrNull()
                                    ?: wt.displayName,
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultDeck(state: EstimatorUiState) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(text = "Live estimate", style = MaterialTheme.typography.titleMedium)

            val res = state.result
            if (res == null) {
                Text(text = "Enter positive dimensions to illuminate pricing.", modifier = Modifier.padding(top = 8.dp))
                return@Column
            }

            StatisticRow(
                headline = "Area (${String.format("%.0f", res.areaSqCm)} cm²)",
                sub = "Surface coverage on the bench",
                icon = Icons.Rounded.Calculate,
            )

            MetricRow(title = "Volume", value = String.format("%.0f cc", res.volumeCc))
            MetricRow(title = "Timber envelope (incl. wastage)", value = String.format("%.0f cc", res.woodRequiredCc))
            MetricRow(title = "Material ₹", value = formatInr(res.materialCostInr))
            MetricRow(title = "Fabrication ₹", value = formatInr(res.laborCostInr))
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Total ${formatInr(res.totalInr)}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun MetricRow(title: String, value: String) {
    Column(Modifier.padding(vertical = 6.dp).fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun StatisticRow(headline: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(modifier = Modifier.padding(vertical = 6.dp).fillMaxWidth()) {
        Icon(icon, tint = MaterialTheme.colorScheme.primary, contentDescription = null)
        Column(Modifier.padding(start = 8.dp)) {
            Text(headline, style = MaterialTheme.typography.titleSmall)
            Text(sub, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun QuoteSaveDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var customer by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("Custom fabrication") }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    if (customer.isNotBlank()) {
                        onConfirm(customer.trim(), label)
                    }
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Dismiss") } },
        title = { Text("Archive quote locally") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = customer,
                    onValueChange = { customer = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Customer") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Piece / scenario") },
                    singleLine = true,
                )
            }
        },
    )
}
