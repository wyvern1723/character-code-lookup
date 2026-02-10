package com.wyvernlab.charactercodelookup.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Utility class for persisting the user's selected encoding names using SharedPreferences.
 *
 * The first time the app is launched (or after clearing data), [hasSavedSelection] returns false,
 * indicating that the default encodings should be used. Once the user confirms a selection,
 * [saveSelectedEncodings] stores it and subsequent launches will restore that selection.
 */
class EncodingPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Whether the user has ever saved a custom encoding selection.
     */
    val hasSavedSelection: Boolean
        get() = prefs.contains(KEY_SELECTED_ENCODINGS)

    /**
     * Loads the persisted set of selected encoding names.
     * Returns an empty set if nothing has been saved yet.
     */
    fun loadSelectedEncodings(): Set<String> {
        return prefs.getStringSet(KEY_SELECTED_ENCODINGS, emptySet()) ?: emptySet()
    }

    /**
     * Persists the given set of selected encoding names.
     */
    fun saveSelectedEncodings(names: Set<String>) {
        prefs.edit {
            putStringSet(KEY_SELECTED_ENCODINGS, names)
        }
    }

    /**
     * Loads the persisted display format preference.
     * Returns true (hex) by default if nothing has been saved yet.
     */
    fun loadUseHex(): Boolean {
        return prefs.getBoolean(KEY_USE_HEX, true)
    }

    /**
     * Persists the display format preference (hex vs decimal).
     */
    fun saveUseHex(useHex: Boolean) {
        prefs.edit {
            putBoolean(KEY_USE_HEX, useHex)
        }
    }

    companion object {
        private const val PREFS_NAME = "encoding_prefs"
        private const val KEY_SELECTED_ENCODINGS = "selected_encodings"
        private const val KEY_USE_HEX = "use_hex"
    }
}
