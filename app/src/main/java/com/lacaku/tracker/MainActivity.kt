package com.lacaku.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lacaku.tracker.data.AppThemeMode
import com.lacaku.tracker.ui.AppNavigation
import com.lacaku.tracker.ui.MediaViewModel
import com.lacaku.tracker.ui.theme.LacakKuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as LacakKuApp
        val factory = MediaViewModel.Factory(
            app.repository,
            app.backupManager,
            app.coverStorage,
            app.themePreferences
        )

        setContent {
            val viewModel: MediaViewModel = viewModel(factory = factory)
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            LacakKuTheme(darkTheme = darkTheme) {
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
