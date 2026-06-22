package com.mak1m.managermax

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.mak1m.managermax.data.local.datastore.SettingsKeys
import com.mak1m.managermax.data.local.datastore.settingsDataStore
import com.mak1m.managermax.presentation.navigation.NavGraph
import com.mak1m.managermax.presentation.theme.ManagerMaxTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.map

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @SuppressLint("FlowOperatorInvokedInComposition")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val darkModePreference by settingsDataStore.data
                .map { preferences ->
                    preferences[SettingsKeys.DARK_MODE] ?: "SYSTEM"
                }
                .collectAsState(initial = "SYSTEM")

            val isSystemDark = isSystemInDarkTheme()
            val darkTheme = when (darkModePreference) {
                "LIGHT" -> false
                "DARK" -> true
                else -> isSystemDark
            }

            ManagerMaxTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavGraph()
                }
            }
        }
    }
}