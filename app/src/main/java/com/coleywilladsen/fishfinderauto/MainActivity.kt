package com.coleywilladsen.fishfinderauto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.coleywilladsen.fishfinderauto.ui.FishingConditionsScreen
import com.coleywilladsen.fishfinderauto.ui.theme.FishFinderAutoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FishFinderAutoTheme {
                FishingConditionsScreen()
            }
        }
    }
}
