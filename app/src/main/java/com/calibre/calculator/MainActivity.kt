package com.calibre.calculator

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calibre.calculator.data.preferences.ThemePreferencesRepository
import com.calibre.calculator.ui.components.FeedbackSettings
import com.calibre.calculator.ui.components.LocalFeedbackSettings
import com.calibre.calculator.ui.screens.CalculatorScreen
import com.calibre.calculator.ui.screens.CurrencyConverterScreen
import com.calibre.calculator.ui.screens.SettingsScreen
import com.calibre.calculator.ui.theme.CalibreTheme
import com.calibre.calculator.viewmodel.CalculatorScreenMode
import com.calibre.calculator.viewmodel.CalculatorViewModel
import com.calibre.calculator.viewmodel.CalculatorViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferencesRepository = ThemePreferencesRepository(applicationContext)
        val factory = CalculatorViewModelFactory(preferencesRepository)

        setContent {
            val viewModel: CalculatorViewModel = viewModel(factory = factory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Intercept Android Back button / gesture so it steps back inside the app instead of closing
            val shouldHandleBack = uiState.screenMode != CalculatorScreenMode.CALCULATOR ||
                uiState.isHistoryOpen ||
                uiState.isScientificExpanded

            BackHandler(enabled = shouldHandleBack) {
                when {
                    uiState.screenMode != CalculatorScreenMode.CALCULATOR -> viewModel.onBackToCalculator()
                    uiState.isHistoryOpen -> viewModel.onToggleHistory()
                    uiState.isScientificExpanded -> viewModel.onToggleScientificMode()
                }
            }

            LaunchedEffect(uiState.isDarkTheme) {
                val barStyle = if (uiState.isDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            val feedbackSettings = FeedbackSettings(
                soundsEnabled = uiState.buttonSoundsEnabled,
                soundStyle = uiState.buttonSoundStyle,
                hapticsEnabled = uiState.hapticsEnabled
            )

            CalibreTheme(
                darkTheme = uiState.isDarkTheme,
                designStyle = uiState.designStyle,
                fontStyle = uiState.fontStyle
            ) {
                CompositionLocalProvider(LocalFeedbackSettings provides feedbackSettings) {
                    AnimatedContent(
                        targetState = uiState.screenMode,
                        transitionSpec = {
                            if (targetState == CalculatorScreenMode.CALCULATOR) {
                                (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { -it / 6 })
                                    .togetherWith(fadeOut(tween(140)) + slideOutHorizontally(tween(200)) { it / 6 })
                            } else {
                                (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 6 })
                                    .togetherWith(fadeOut(tween(140)) + slideOutHorizontally(tween(200)) { -it / 6 })
                            }
                        },
                        label = "screenMode"
                    ) { mode ->
                        when (mode) {
                            CalculatorScreenMode.CALCULATOR -> CalculatorScreen(
                                state = uiState,
                                onDigit = viewModel::onDigit,
                                onDecimal = viewModel::onDecimal,
                                onOperator = viewModel::onOperator,
                                onPercent = viewModel::onPercent,
                                onToggleSign = viewModel::onToggleSign,
                                onDelete = viewModel::onDelete,
                                onClear = viewModel::onClear,
                                onEquals = viewModel::onEquals,
                                onMemoryClear = viewModel::onMemoryClear,
                                onMemoryAdd = viewModel::onMemoryAdd,
                                onMemorySubtract = viewModel::onMemorySubtract,
                                onMemoryRecall = viewModel::onMemoryRecall,
                                onToggleSecond = viewModel::onToggleSecond,
                                onToggleRadians = viewModel::onToggleRadians,
                                onLeftParen = viewModel::onLeftParen,
                                onRightParen = viewModel::onRightParen,
                                onFunction = viewModel::onFunction,
                                onConstant = viewModel::onConstant,
                                onUnaryTransform = viewModel::onUnaryTransform,
                                onFactorial = viewModel::onFactorial,
                                onScientificNotation = viewModel::onScientificNotation,
                                onToggleScientificMode = viewModel::onToggleScientificMode,
                                onToggleHistory = viewModel::onToggleHistory,
                                onRecallHistoryEntry = viewModel::onRecallHistoryEntry,
                                onClearHistory = viewModel::onClearHistory,
                                onOpenCurrency = viewModel::onOpenCurrency,
                                onOpenSettings = viewModel::onOpenSettings,
                                onToggleTheme = viewModel::onToggleTheme
                            )
                            CalculatorScreenMode.CURRENCY -> CurrencyConverterScreen(
                                fromCode = uiState.fromCurrencyCode,
                                toCode = uiState.toCurrencyCode,
                                input = uiState.currencyInput,
                                result = uiState.currencyResult,
                                onBack = viewModel::onBackToCalculator,
                                onDigit = viewModel::onCurrencyDigit,
                                onDelete = viewModel::onCurrencyDelete,
                                onClear = viewModel::onCurrencyClear,
                                onSwap = viewModel::onSwapCurrencies,
                                onSelectFrom = viewModel::onSelectFromCurrency,
                                onSelectTo = viewModel::onSelectToCurrency
                            )
                            CalculatorScreenMode.SETTINGS -> SettingsScreen(
                                isDarkTheme = uiState.isDarkTheme,
                                designStyle = uiState.designStyle,
                                buttonSoundsEnabled = uiState.buttonSoundsEnabled,
                                buttonSoundStyle = uiState.buttonSoundStyle,
                                fontStyle = uiState.fontStyle,
                                hapticsEnabled = uiState.hapticsEnabled,
                                onBack = viewModel::onBackToCalculator,
                                onToggleTheme = viewModel::onToggleTheme,
                                onSelectDesignStyle = viewModel::onSelectDesignStyle,
                                onToggleSounds = viewModel::onToggleButtonSounds,
                                onSelectSoundStyle = viewModel::onSelectSoundStyle,
                                onSelectFontStyle = viewModel::onSelectFontStyle,
                                onToggleHaptics = viewModel::onToggleHaptics
                            )
                        }
                    }
                }
            }
        }
    }
}
