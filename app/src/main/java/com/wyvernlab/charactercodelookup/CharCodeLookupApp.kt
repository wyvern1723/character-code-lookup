package com.wyvernlab.charactercodelookup

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wyvernlab.charactercodelookup.ui.screens.CharacterLookupScreen
import com.wyvernlab.charactercodelookup.ui.theme.CharacterCodeLookupTheme


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharCodeLookupApp(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
) {
    CharacterCodeLookupTheme(darkTheme = useDarkTheme) {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("Character Code Lookup") }, actions = { })
            }) { padding ->
            CharacterLookupScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            )
        }
    }
}
