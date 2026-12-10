package com.fleaudie.finora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleaudie.finora.ui.AppRoot
import com.fleaudie.finora.ui.theme.AppThemeViewModel
import com.fleaudie.finora.ui.theme.FinoraTheme
import com.fleaudie.finora.ui.theme.resolveDarkTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val appThemeViewModel: AppThemeViewModel = hiltViewModel()
            val themeMode by appThemeViewModel.themeMode.collectAsStateWithLifecycle()

            val darkTheme =
                resolveDarkTheme(
                    themeMode = themeMode,
                    isSystemDark = isSystemInDarkTheme(),
                )

            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle =
                        SystemBarStyle.auto(
                            lightScrim = android.graphics.Color.TRANSPARENT,
                            darkScrim = android.graphics.Color.TRANSPARENT,
                            detectDarkMode = { darkTheme },
                        ),
                    navigationBarStyle =
                        SystemBarStyle.auto(
                            lightScrim = android.graphics.Color.TRANSPARENT,
                            darkScrim = android.graphics.Color.TRANSPARENT,
                            detectDarkMode = { darkTheme },
                        ),
                )
            }

            FinoraTheme(darkTheme = darkTheme) {
                AppRoot()
            }
        }
    }
}
