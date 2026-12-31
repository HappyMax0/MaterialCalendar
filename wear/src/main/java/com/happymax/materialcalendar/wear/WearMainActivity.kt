package com.happymax.materialcalendar.wear

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.viewmodel.compose.viewModel
import com.happymax.materialcalendar.wear.ui.WearMaterialCalendarApp

class WearMainActivity : ComponentActivity() {

    private val requestedPage = mutableIntStateOf(PAGE_CALENDAR)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedPage.intValue = extractTargetPage(intent)

        setContent {
            val vm: WearCalendarViewModel = viewModel()
            WearMaterialCalendarApp(
                viewModel = vm,
                initialPage = requestedPage.intValue,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedPage.intValue = extractTargetPage(intent)
    }

    private fun extractTargetPage(intent: Intent?): Int {
        return (intent?.getIntExtra(EXTRA_INITIAL_PAGE, PAGE_CALENDAR) ?: PAGE_CALENDAR)
            .coerceIn(PAGE_CALENDAR, PAGE_SETTINGS)
    }

    companion object {
        const val EXTRA_INITIAL_PAGE = "extra_initial_page"
        const val PAGE_CALENDAR = 0
        const val PAGE_ALMANAC = 1
        const val PAGE_HOLIDAYS = 2
        const val PAGE_SETTINGS = 3
    }
}
