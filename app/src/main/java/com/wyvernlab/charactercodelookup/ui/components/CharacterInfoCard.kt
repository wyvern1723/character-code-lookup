package com.wyvernlab.charactercodelookup.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wyvernlab.charactercodelookup.model.EncodingInfo
import com.wyvernlab.charactercodelookup.util.formatBytesAsNumber
import java.nio.CharBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.nio.charset.UnsupportedCharsetException


/**
 * Composable card that displays information for a single character (code point)
 * across various selected encodings.
 *
 * @param codePoint The Unicode code point of the character to display.
 * @param selectedEncodings A list of [EncodingInfo] objects for which to show the character's encoded value.
 * @param useHex If true, values are displayed in hexadecimal; otherwise, in decimal.
 */
@Composable
fun CharacterInfoCard(
    codePoint: Int, selectedEncodings: List<EncodingInfo>, useHex: Boolean
) {
    // Convert the code point back to its string representation for display and encoding.
    val charString = String(Character.toChars(codePoint))

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        SelectionContainer {
            Column(
                modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Display the character itself with a prominent style.
                Text(charString, style = MaterialTheme.typography.titleMedium)

                // Iterate through each selected encoding and display its value.
                selectedEncodings.forEach { enc ->
                    val label = enc.displayName
                    var value: String

                    when {
                        // Handle the virtual Unicode code point display.
                        enc.isVirtual && enc.name == "VIRTUAL_UNICODE" -> {
                            value = if (useHex) {
                                "U+${codePoint.toString(16).uppercase().padStart(4, '0')}"
                            } else {
                                codePoint.toString()
                            }
                        }

                        // Handle all real Charset encodings.
                        else -> {
                            try {
                                val charset = Charset.forName(enc.name)
                                // Get the encoder and set it to report an exception when an unmappable character is encountered.
                                val encoder = charset.newEncoder()
                                    .onUnmappableCharacter(CodingErrorAction.REPORT)

                                val charBuffer = CharBuffer.wrap(charString)
                                // Perform the encoding. If the character cannot be encoded, CharacterCodingException will be thrown here.
                                val byteBuffer = encoder.encode(charBuffer)

                                // Get the actual encoded byte array.
                                val bytes = ByteArray(byteBuffer.remaining())
                                byteBuffer.get(bytes)

                                value = formatBytesAsNumber(bytes, useHex)

                            } catch (e: UnsupportedCharsetException) {
                                // Catch if the Charset is not supported on the current platform.
                                value = "Unsupported Encoding"
                            } catch (e: CharacterCodingException) {
                                // Catch if the character cannot be encoded in the given charset.
                                value = "Cannot Encode"
                            } catch (e: Exception) {
                                // Catch any other unexpected errors during encoding.
                                value = "—" // Generic error placeholder
                            }
                        }
                    }

                    Text("$label: $value")
                }
            }
        }
    }
}
