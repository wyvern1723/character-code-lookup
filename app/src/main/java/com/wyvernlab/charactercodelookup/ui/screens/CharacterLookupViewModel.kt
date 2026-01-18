package com.wyvernlab.charactercodelookup.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wyvernlab.charactercodelookup.model.EncodingInfo
import com.wyvernlab.charactercodelookup.util.getAvailableEncodings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CharacterLookupViewModel : ViewModel() {
    // UI state, exposed as a read-only StateFlow for Compose to observe.
    private val _uiState = MutableStateFlow(CharacterLookupUiState())
    val uiState: StateFlow<CharacterLookupUiState> = _uiState.asStateFlow()

    // All available encodings, loaded once when the ViewModel is created.
    // This data is static and doesn't change during the app's lifecycle.
    val allEncodings: List<EncodingInfo> = getAvailableEncodings()

    init {
        loadDefaultEncodings()
    }

    /**
     * Initializes the selected encodings based on which ones are marked as `isEnabledByDefault`.
     */
    private fun loadDefaultEncodings() {
        _uiState.update { state ->
            state.copy(
                selectedEncodingNames = allEncodings
                    .filter { it.isEnabledByDefault }
                    .map { it.name }
                    .toSet()
            )
        }
    }

    /**
     * Updates the input string in the UI state.
     * @param newInput The new string entered by the user.
     */
    fun onInputChange(newInput: String) {
        _uiState.update { it.copy(input = newInput) }
    }

    /**
     * Toggles the display format between hexadecimal and decimal.
     */
    fun toggleFormat() {
        _uiState.update { it.copy(useHex = !it.useHex) }
    }

    /**
     * Updates the set of selected encoding names.
     * @param encodings The new set of selected encoding names.
     */
    fun updateSelectedEncodings(encodings: Set<String>) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedEncodingNames = encodings) }
        }
    }
}

/**
 * Data class representing the current UI state of the character lookup screen.
 * @param input The text currently entered by the user.
 * @param selectedEncodingNames The names of the encodings currently selected for display.
 * @param useHex True if values should be displayed in hexadecimal, false for decimal.
 */
data class CharacterLookupUiState(
    val input: String = "",
    val selectedEncodingNames: Set<String> = emptySet(),
    val useHex: Boolean = true
)
