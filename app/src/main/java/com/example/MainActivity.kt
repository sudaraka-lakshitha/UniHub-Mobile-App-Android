package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.ui.screens.SetupLoginScreen
import com.example.ui.screens.UniHubApp
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AcademicViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AcademicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences("unihub_prefs", Context.MODE_PRIVATE) }
            val systemDark = isSystemInDarkTheme()
            var darkThemeOverride by remember { mutableStateOf(prefs.getBoolean("theme_override_dark", systemDark)) }
            
            var onboardingCompleted by remember { mutableStateOf(prefs.getBoolean("onboarding_completed", false)) }

            MyApplicationTheme(darkTheme = darkThemeOverride) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!onboardingCompleted) {
                        SetupLoginScreen(
                            initialIsDark = darkThemeOverride,
                            onComplete = { name, isDark ->
                                darkThemeOverride = isDark
                                prefs.edit()
                                    .putBoolean("theme_override_dark", isDark)
                                    .putBoolean("onboarding_completed", true)
                                    .apply()
                                
                                viewModel.saveProfile(name = name)
                                onboardingCompleted = true
                            }
                        )
                    } else {
                        UniHubApp(
                            viewModel = viewModel,
                            isDarkTheme = darkThemeOverride,
                            onThemeToggle = {
                                darkThemeOverride = !darkThemeOverride
                                prefs.edit().putBoolean("theme_override_dark", darkThemeOverride).apply()
                            }
                        )
                    }
                }
            }
        }
    }
}
