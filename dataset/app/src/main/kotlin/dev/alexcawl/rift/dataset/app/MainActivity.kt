package dev.alexcawl.rift.dataset.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.alexcawl.rift.dataset.generator.scenes.cardScene
import dev.alexcawl.rift.dataset.ui.Render

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Render(remember { cardScene() }, Modifier.windowInsetsPadding(WindowInsets.systemBars))
            }
        }
    }
}
