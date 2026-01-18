package com.wyvernlab.charactercodelookup.util

import java.math.BigInteger


/**
 * Interprets a byte array as a positive (unsigned) big-endian integer
 * and formats it as a hexadecimal or decimal string.
 *
 * This is particularly useful for displaying the raw byte values of characters
 * in various encodings (e.g., UTF-8, GBK).
 *
 * @param bytes The byte array to format.
 * @param useHex If true, formats as hexadecimal (e.g., "0xAB CD"), otherwise as decimal.
 * @return A formatted string representation of the byte array, or "—" if the array is empty.
 */
fun formatBytesAsNumber(bytes: ByteArray, useHex: Boolean): String {
    if (bytes.isEmpty()) return "—"

    // BigInteger(1, bytes) correctly interprets the byte array as a positive big-endian integer.
    val bigInt = BigInteger(1, bytes)

    return if (useHex) {
        // Hexadecimal format: prepend "0x" and convert to uppercase hex string.
        "0x${bigInt.toString(16).uppercase()}"
    } else {
        // Decimal format: simply convert to string.
        bigInt.toString()
    }
}