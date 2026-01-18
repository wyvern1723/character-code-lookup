package com.wyvernlab.charactercodelookup.util

import com.wyvernlab.charactercodelookup.model.EncodingInfo
import java.nio.charset.Charset

// Constants for encoding names that are enabled by default
private val DEFAULT_ENABLED_ENCODINGS = setOf("GBK", "UTF-8", "US-ASCII")

// Constants for preferred real encodings to display first
private val PREFERRED_REAL_ENCODING_NAMES =
    listOf("UTF-8", "UTF-16", "US-ASCII", "GBK", "Big5", "Shift_JIS")

fun getAvailableEncodings(): List<EncodingInfo> {
    // 1. Get all real Charset encodings.
    val realCharsetNames =
        Charset.availableCharsets().keys.sortedWith(String.CASE_INSENSITIVE_ORDER)

    // 2. Define virtual encodings that are not actual Java Charsets but are useful for the app.
    val virtualEncodings = listOf(
        EncodingInfo(
            name = "VIRTUAL_UNICODE",
            displayName = "Unicode",
            isVirtual = true,
            isEnabledByDefault = true
        )
    )

    // 3. Create EncodingInfo objects for preferred real encodings.
    val preferredRealInfos =
        PREFERRED_REAL_ENCODING_NAMES.filter { it in realCharsetNames } // Ensure the preferred encoding actually exists
            .map { name ->
                EncodingInfo(
                    name = name,
                    displayName = name,
                    isEnabledByDefault = name in DEFAULT_ENABLED_ENCODINGS
                )
            }


    // 4. Create EncodingInfo objects for all other real encodings.
    val otherRealInfos = realCharsetNames.filter { it !in PREFERRED_REAL_ENCODING_NAMES }
        .map { name -> EncodingInfo(name = name, displayName = name) }

    // 5. Combine all lists, ensuring uniqueness by name.
    // Order: Virtual -> Preferred Real -> Other Real
    return (virtualEncodings + preferredRealInfos + otherRealInfos).distinctBy { it.name }
}
