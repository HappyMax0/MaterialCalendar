package com.happymax.materialcalendar

import android.content.Intent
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
import androidx.compose.runtime.mutableStateOf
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
import java.time.LocalDate

data class DeepLinkRequest(
    val id: Long,
    val destination: AppDestination?,
    val date: LocalDate?,
)

class MainActivity : AppCompatActivity() {

    private val pendingDeepLink = mutableStateOf<DeepLinkRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        parseIntentDeepLink(intent)

        setContent {
            MaterialCalendarRoot(
                deepLink = pendingDeepLink.value,
                onDeepLinkConsumed = { pendingDeepLink.value = null },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        parseIntentDeepLink(intent)
    }

    private fun parseIntentDeepLink(intent: Intent?) {
        if (intent == null) return
        val destRaw = intent.getStringExtra(EXTRA_INITIAL_DESTINATION)
        val dateRaw = intent.getStringExtra(EXTRA_INITIAL_DATE)
        if (destRaw.isNullOrBlank() && dateRaw.isNullOrBlank()) return

        val destination = destRaw?.let { name ->
            runCatching { AppDestination.valueOf(name) }.getOrNull()
        }
        val date = dateRaw?.let { raw ->
            runCatching { LocalDate.parse(raw) }.getOrNull()
        }
        if (destination != null || date != null) {
            pendingDeepLink.value = DeepLinkRequest(
                id = System.nanoTime(),
                destination = destination,
                date = date,
            )
        }
    }

    companion object {
        const val EXTRA_INITIAL_DESTINATION = "extra_initial_destination"
        const val EXTRA_INITIAL_DATE = "extra_initial_date"
    }
}

@Composable
fun MaterialCalendarRoot(
    viewModel: MaterialCalendarViewModel = viewModel(),
    deepLink: DeepLinkRequest? = null,
    onDeepLinkConsumed: () -> Unit = {},
) {
    val prefs by viewModel.preferences.collectAsState()
    val destination by viewModel.currentDestination.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val foldableInfo = rememberFoldableWindowInfo()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(deepLink?.id) {
        val req = deepLink ?: return@LaunchedEffect
        if (req.date != null) {
            viewModel.selectDate(req.date)
        }
        if (req.destination != null) {
            viewModel.navigateTo(req.destination)
        }
        onDeepLinkConsumed()
    }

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
