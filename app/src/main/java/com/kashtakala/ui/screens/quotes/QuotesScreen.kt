package com.kashtakala.ui.screens.quotes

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kashtakala.database.QuoteEntity
import com.kashtakala.di.AppViewModelFactory
import com.kashtakala.di.LocalAppContainer
import com.kashtakala.model.WoodType
import com.kashtakala.utils.formatInr
import com.kashtakala.viewmodel.QuotesViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuotesRoute() {
    val vm: QuotesViewModel = viewModel(factory = AppViewModelFactory(LocalAppContainer.current))
    val quotes by vm.quotes.collectAsStateWithLifecycle()
    val editing by vm.editing.collectAsStateWithLifecycle()

    Surface(color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 130.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(text = "Quote ledger", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Local-only snapshot of estimator exports — synced with Kashta estimator.",
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
            }
            items(items = quotes, key = { it.id }) { quote ->
                QuoteHistoryCard(
                    quote = quote,
                    onDelete = { vm.delete(quote) },
                    onEdit = { vm.beginEdit(quote) },
                )
            }
            if (quotes.isEmpty()) {
                item {
                    OutlinedCard(Modifier.fillMaxWidth()) {
                        Text(
                            text = "Quotes you archive from Estimator populate this gallery.",
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                }
            }
        }
    }

    editing?.let { entity ->
        EditQuoteDialog(
            entity = entity,
            onDismiss = vm::dismissEdit,
            onSave = vm::persistEdit,
        )
    }
}

@Composable
private fun QuoteHistoryCard(
    quote: QuoteEntity,
    onDelete: (QuoteEntity) -> Unit,
    onEdit: (QuoteEntity) -> Unit,
) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(quote.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("${quote.lengthCm.toInt()}×${quote.widthCm.toInt()}×${quote.heightCm.toInt()} cm · ${quote.furnitureLabel}", style = MaterialTheme.typography.bodySmall)
                }
                Row {
                    IconButton(onClick = { onEdit(quote) }) {
                        Icon(Icons.Rounded.EditNote, contentDescription = "Edit quote")
                    }
                    IconButton(onClick = { onDelete(quote) }) {
                        Icon(Icons.Rounded.Delete, tint = MaterialTheme.colorScheme.error, contentDescription = "Delete quote")
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Wood", style = MaterialTheme.typography.labelSmall)
                    Text(quote.woodType, style = MaterialTheme.typography.titleSmall)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Archived", style = MaterialTheme.typography.labelSmall)
                    Text(formatTimestamp(quote.createdAtEpoch))
                }
            }
            Text(
                text = formatInr(quote.totalInr),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun EditQuoteDialog(entity: QuoteEntity, onDismiss: () -> Unit, onSave: (QuoteEntity) -> Unit) {
    var customer by remember(entity.id) { mutableStateOf(entity.customerName) }
    var furniture by remember(entity.id) { mutableStateOf(entity.furnitureLabel) }
    var length by remember(entity.id) { mutableStateOf(entity.lengthCm.toPlainStringSafe()) }
    var width by remember(entity.id) { mutableStateOf(entity.widthCm.toPlainStringSafe()) }
    var height by remember(entity.id) { mutableStateOf(entity.heightCm.toPlainStringSafe()) }

    var woodType by remember(entity.id) { mutableStateOf(WoodType.fromDisplay(entity.woodType)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val l = length.toFloatOrNull()
                    val w = width.toFloatOrNull()
                    val h = height.toFloatOrNull()
                    if (customer.isBlank() || l == null || w == null || h == null) return@TextButton

                    val base =
                        entity.copy(
                            customerName = customer.trim(),
                            furnitureLabel = furniture.trim(),
                            lengthCm = l,
                            widthCm = w,
                            heightCm = h,
                            woodType = woodType.displayName,
                        )
                    QuotesViewModel.recomputeTotals(base)?.let(onSave)
                },
            ) { Text("Persist changes") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Discard") } },
        title = { Text("Refine archived quote") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = customer, onValueChange = { customer = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Customer") })
                OutlinedTextField(value = furniture, onValueChange = { furniture = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Furniture narrative") })

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = length, onValueChange = { length = it.filterNumeric() }, modifier = Modifier.weight(1f), label = { Text("L") })
                    OutlinedTextField(value = width, onValueChange = { width = it.filterNumeric() }, modifier = Modifier.weight(1f), label = { Text("W") })
                    OutlinedTextField(value = height, onValueChange = { height = it.filterNumeric() }, modifier = Modifier.weight(1f), label = { Text("H") })
                }

                Text("Wood selection", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(WoodType.entries, key = { it.name }) { wt ->
                        FilterChip(
                            selected = woodType == wt,
                            onClick = { woodType = wt },
                            label = { Text(wt.displayName) },
                        )
                    }
                }
            }
        },
    )
}



private fun Float.toPlainStringSafe(): String = if (this % 1f == 0f) "${this.toInt()}" else "$this"

private fun formatTimestamp(epoch: Long): String =
    SimpleDateFormat("MMM d yyyy", Locale.getDefault()).format(Date(epoch))

private fun String.filterNumeric(): String = filter { it.isDigit() || it == '.' }
