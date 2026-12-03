package com.example.focusbuilder

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.focusbuilder.data.ProgressStore
import com.example.focusbuilder.navigation.AppNavigation
import com.example.focusbuilder.ui.theme.FocusBuilderTheme
import com.example.focusbuilder.util.SoundManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 15+ always draws apps edge-to-edge. The app uses a light theme only,
        // so keep dark status/navigation bar icons on transparent bars.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        // Initialize centralized sound pool
        SoundManager.init(applicationContext)

        // On-device practice stats for the Parent Dashboard
        ProgressStore.init(applicationContext)

        // Initialize RevenueCat
        com.example.focusbuilder.billing.RevenueCatManager.init(applicationContext)

        setContent {
            FocusBuilderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Keep every screen clear of the status bar, navigation bar,
                    // display cutouts and the keyboard.
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        AppNavigation()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ProgressStore.onAppResumed()
    }

    override fun onPause() {
        ProgressStore.onAppPaused()
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        SoundManager.release()
    }
}
