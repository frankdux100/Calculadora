package com.micalculadora.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.micalculadora.app.ui.CalculatorActions
import com.micalculadora.app.ui.CalculatorScreen
import com.micalculadora.app.ui.CalculatorViewModel
import com.micalculadora.app.ui.theme.CalculadoraTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CalculatorViewModel by viewModels { CalculatorViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val dark = state.darkTheme ?: isSystemInDarkTheme()
            SideEffect {
                // Íconos del sistema oscuros sobre el fondo claro, y al revés.
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            CalculadoraTheme(dark) {
                CalculatorScreen(
                    state = state,
                    dark = dark,
                    actions = CalculatorActions(
                        onKey = viewModel::onAction,
                        onToggleScientific = viewModel::toggleScientific,
                        onToggleAngleMode = viewModel::toggleAngleMode,
                        onToggleTheme = { viewModel.setDarkTheme(!dark) },
                        onRecall = viewModel::recall,
                        onClearHistory = viewModel::clearHistory,
                        onNoticeShown = viewModel::noticeShown,
                    ),
                )
            }
        }
    }
}
