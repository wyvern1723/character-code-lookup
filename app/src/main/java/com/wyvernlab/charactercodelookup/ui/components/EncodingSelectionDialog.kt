package com.wyvernlab.charactercodelookup.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.wyvernlab.charactercodelookup.model.EncodingInfo

/**
 * A dialog for selecting which character encodings to display, with a search function.
 *
 * @param allEncodings A list of all available encoding information.
 * @param selectedNames The currently selected encoding names.
 * @param onSelectionChanged Callback to be invoked when the selection is confirmed.
 * @param onDismiss Callback to be invoked when the dialog is dismissed (e.g., by clicking outside or cancel).
 */
@Composable
fun EncodingSelectionDialog(
    allEncodings: List<EncodingInfo>,
    selectedNames: Set<String>,
    onSelectionChanged: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    // `currentSelection` holds the transient state of selected items within the dialog.
    var currentSelection by remember {
        mutableStateOf(selectedNames)
    }

    // Filter the list of encodings based on the search query.
    val filtered = remember(query, allEncodings) {
        if (query.isBlank()) {
            allEncodings
        } else {
            allEncodings.filter {
                it.displayName.contains(query, ignoreCase = true) || it.name.contains(
                    query,
                    ignoreCase = true
                )
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .padding(vertical = 24.dp)
            ) {
                Text(
                    "Select Encodings",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search Encodings") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                )

                Spacer(Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                ) {
                    items(
                        items = filtered, key = { it.name }) { enc ->
                        val isChecked = currentSelection.contains(enc.name)
                        val isDefault = enc.isEnabledByDefault

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Toggle selection: create a new set to ensure Compose detects the change.
                                    currentSelection = if (isChecked) {
                                        currentSelection - enc.name
                                    } else {
                                        currentSelection + enc.name
                                    }
                                }
                                .padding(vertical = 16.dp, horizontal = 24.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = null,
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = enc.displayName + if (isDefault) " (Default)" else "",
                                modifier = Modifier.weight(1f),
                                style = if (isChecked) MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.primary
                                ) else MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    TextButton(onClick = {
                        // Reset selection to only the encodings marked as default.
                        currentSelection =
                            allEncodings.filter { it.isEnabledByDefault }.map { it.name }.toSet()
                    }) {
                        Text("Reset")
                    }

                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }

                    Button(onClick = {
                        onSelectionChanged(currentSelection) // Confirm and apply selection
                        onDismiss()
                    }) {
                        Text("OK")
                    }
                }
            }
        }
    }
}