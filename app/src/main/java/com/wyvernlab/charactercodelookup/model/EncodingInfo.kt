package com.wyvernlab.charactercodelookup.model

/**
 * Data class to hold information about a character encoding.
 *
 * @param name The programmatic name of the encoding (e.g., "UTF-8", "GBK").
 * @param displayName The user-friendly name of the encoding (e.g., "UTF-8", "GBK").
 * @param isVirtual True if this encoding is not a real Java Charset but a custom representation (e.g., Unicode code point).
 * @param isEnabledByDefault True if this encoding should be selected for display when the app starts or settings are reset.
 */
data class EncodingInfo(
    val name: String,
    val displayName: String,
    val isVirtual: Boolean = false,
    val isEnabledByDefault: Boolean = false
)