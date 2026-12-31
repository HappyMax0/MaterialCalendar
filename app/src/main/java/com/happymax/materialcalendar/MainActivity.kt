package com.happymax.materialcalendar

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.happymax.materialcalendar.data.model.AppDestination
import com.happymax.materialcalendar.ui.MaterialCalendarViewModel
import com.happymax.materialcalendar.ui.adaptive.AdaptiveNavigationShell
import com.happymax.materialcalendar.ui.adaptive.LocalFoldableWindowInfo
import com.happymax.materialcalendar.ui.adaptive.rememberFoldableWindowInfo
import com.happymax.materialcalendar.ui.screens.almanac.OldAlmanacScreen
import com.happymax.materialcalendar.ui.screens.calendar.CalendarScreen
import com.happymax.materialcalendar.ui.screens.holidays.HolidaysScreen
import com.happymax.materialcalendar.ui.screens.settings.SettingsScreen
import com.happymax.materialcalendar.ui.screens.toolbox.ToolboxScreen
import com.happymax.materialcalendar.ui.theme.MaterialCalendarTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialCalendarRoot()
        }
    }
}

@Composable
fun MaterialCalendarRoot(
    viewModel: MaterialCalendarViewModel = viewModel(),
) {
    val prefs by viewModel.preferences.collectAsState()
    val destination by viewModel.currentDestination.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val foldableInfo = rememberFoldableWindowInfo()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeStatusMessage()
        }
    }

    MaterialCalendarTheme(
        designStyle = prefs.designThemeStyle,
        colorMode = prefs.colorThemeMode,
        useDynamicColor = prefs.useDynamicColor,
        accentPreset = prefs.accentPreset,
    ) {
        CompositionLocalProvider(LocalFoldableWindowInfo provides foldableInfo) {
            Box(modifier = Modifier.fillMaxSize()) {
                AdaptiveNavigationShell(
                    currentDestination = destination,
                    onSelectDestination = { viewModel.navigateTo(it) },
                    onQuickToggleThemeStyle = { viewModel.toggleDesignThemeStyle() },
                ) { contentPadding ->
                    Crossfade(
                        targetState = destination,
                        animationSpec = tween(durationMillis = 180),
                        label = "screenCrossfade",
                    ) { target ->
                        when (target) {
                            AppDestination.CALENDAR -> CalendarScreen(viewModel, contentPadding)
                            AppDestination.ALMANAC -> OldAlmanacScreen(viewModel, contentPadding)
                            AppDestination.HOLIDAYS -> HolidaysScreen(viewModel, contentPadding)
                            AppDestination.TOOLBOX -> ToolboxScreen(viewModel, contentPadding)
                            AppDestination.SETTINGS -> SettingsScreen(viewModel, contentPadding)
                        }
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 96.dp),
                )
            }
        }
    }
}
