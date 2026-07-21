package com.avatar.tutor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.avatar.tutor.ui.TutorScreen
import com.avatar.tutor.ui.theme.TutorTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AvatarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            TutorTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TutorScreen(viewModel)
                }
            }
        }
    }
}
