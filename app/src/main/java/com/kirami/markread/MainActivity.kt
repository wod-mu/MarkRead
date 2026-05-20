package com.kirami.markread

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.kirami.markread.ui.MarkReadApp
import com.kirami.markread.ui.theme.LanguageState
import com.kirami.markread.ui.theme.MarkReadTheme
import com.kirami.markread.ui.theme.ThemeState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeState.init(this)
        LanguageState.init(this)
        enableEdgeToEdge()
        setContent {
            MarkReadTheme(darkTheme = ThemeState.isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MarkReadApp()
                }
            }
        }
    }
}