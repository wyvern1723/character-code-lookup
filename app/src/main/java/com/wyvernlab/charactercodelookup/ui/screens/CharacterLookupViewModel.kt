package com.wyvernlab.charactercodelookup.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wyvernlab.charactercodelookup.model.EncodingInfo
import com.wyvernlab.charactercodelookup.util.EncodingPreferences
import com.wyvernlab.charactercodelookup.util.getAvailableEncodings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CharacterLookupViewModel(application: Application) : AndroidViewModel(application) {
    // UI state, exposed as a read-only StateFlow for Compose to observe.
    private val _uiState = MutableStateFlow(CharacterLookupUiState())
    val uiState: StateFlow<CharacterLookupUiState> = _uiState.asStateFlow()

    // All available encodings, loaded once when the ViewModel is created.
    // This data is static and doesn't change during the app's lifecycle.
    val allEncodings: List<EncodingInfo> = getAvailableEncodings()

    // Preferences helper for persisting encoding selections.
    private val encodingPreferences = EncodingPreferences(application)

    init {
        loadPreferences()
    }

    /**
     * Loads persisted preferences (selected encodings and display format).
     * If no saved encoding selection exists (first launch), falls back to the defaults.
     */
    private fun loadPreferences() {
        val savedSelection = if (encodingPreferences.hasSavedSelection) {
            encodingPreferences.loadSelectedEncodings()
        } else {
            allEncodings
                .filter { it.isEnabledByDefault }
                .map { it.name }
                .toSet()
        }

        val savedUseHex = encodingPreferences.loadUseHex()

        _uiState.update { state ->
            state.copy(
                selectedEncodingNames = savedSelection,
                useHex = savedUseHex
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
     * Toggles the display format between hexadecimal and decimal, and persists the choice.
     */
    fun toggleFormat() {
        _uiState.update { it.copy(useHex = !it.useHex) }
        encodingPreferences.saveUseHex(_uiState.value.useHex)
    }

    /**
     * Updates the set of selected encoding names and persists the choice.
     * @param encodings The new set of selected encoding names.
     */
    fun updateSelectedEncodings(encodings: Set<String>) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedEncodingNames = encodings) }
            encodingPreferences.saveSelectedEncodings(encodings)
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
