package com.wyvernlab.charactercodelookup.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wyvernlab.charactercodelookup.ui.components.CharacterInfoCard
import com.wyvernlab.charactercodelookup.ui.components.EncodingSelectionDialog
import kotlin.streams.toList


/**
 * The main screen for character code lookup.
 * Displays an input field, a format toggle, and a list of character encoding details.
 */
@Composable
fun CharacterLookupScreen(
    modifier: Modifier = Modifier, viewModel: CharacterLookupViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val allEncodings = viewModel.allEncodings
    var showEncodingDialog by remember { mutableStateOf(false) }

    // Derived state for selected encodings map, re-calculated only when selectedEncodingNames changes.
    val selectedEncodingsMap by remember {
        derivedStateOf {
            allEncodings.filter { it.name in uiState.selectedEncodingNames }.associateBy { it.name }
        }
    }

    // Derived state for code points, re-calculated only when the input string changes.
    // This correctly handles Unicode surrogate pairs.
    val codePoints by remember {
        derivedStateOf { uiState.input.codePoints().toList() }
    }

    LazyColumn(
        modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            OutlinedTextField(
                value = uiState.input,
                onValueChange = { viewModel.onInputChange(it) },
                label = { Text("Enter Characters") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showEncodingDialog = true }) {
                        Icon(Icons.Default.Menu, contentDescription = "Select Encodings To Display")
                    }
                })
        }

        // Hexadecimal/Decimal toggle button
        item {
            Row(
                horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(onClick = { viewModel.toggleFormat() }) {
                    Text(if (uiState.useHex) "DEC" else "HEX")
                }
            }
        }

        // Empty state or results display
        if (uiState.input.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Please enter characters",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // Display CharacterInfoCard for each code point
            items(count = codePoints.size, key = { index -> index }) { index ->
                CharacterInfoCard(
                    codePoint = codePoints[index],
                    selectedEncodings = selectedEncodingsMap.values.toList(),
                    useHex = uiState.useHex
                )
            }
        }
    }

    // Encoding selection dialog
    if (showEncodingDialog) {
        EncodingSelectionDialog(
            allEncodings = allEncodings,
            selectedNames = uiState.selectedEncodingNames,
            onSelectionChanged = { viewModel.updateSelectedEncodings(it) },
            onDismiss = { showEncodingDialog = false })
    }
}