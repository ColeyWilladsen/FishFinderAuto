package com.coleywilladsen.fishfinderauto.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FishFinderColorScheme = lightColorScheme()

@Composable
fun FishFinderAutoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FishFinderColorScheme,
        content = content,
    )
}
