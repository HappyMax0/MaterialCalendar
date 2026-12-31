package com.happymax.materialcalendar.ui.adaptive

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo

enum class WindowWidthClass {
    COMPACT,   // < 600dp (standard phone / folded cover screen)
    MEDIUM,    // 600dp .. 839dp (unfolded inner foldable portrait / small tablet)
    EXPANDED,  // >= 840dp (unfolded foldable landscape / tablet / desktop)
}

sealed interface DevicePosture {
    data object Normal : DevicePosture

    data class BookPosture(
        val hingeWidthDp: Dp,
        val leftFraction: Float,
        val isSeparating: Boolean,
    ) : DevicePosture

    data class TabletopPosture(
        val hingeHeightDp: Dp,
        val topFraction: Float,
        val isSeparating: Boolean,
    ) : DevicePosture
}

@Immutable
data class FoldableWindowInfo(
    val widthDp: Dp = 412.dp,
    val heightDp: Dp = 915.dp,
    val widthClass: WindowWidthClass = WindowWidthClass.COMPACT,
    val posture: DevicePosture = DevicePosture.Normal,
) {
    val isCompact: Boolean get() = widthClass == WindowWidthClass.COMPACT && posture !is DevicePosture.BookPosture
    val isExpandedOrUnfolded: Boolean get() = widthClass != WindowWidthClass.COMPACT
    val useNavigationRail: Boolean get() = widthDp >= 600.dp || posture is DevicePosture.BookPosture
    val useTwoPaneSideBySide: Boolean get() = widthDp >= 620.dp || posture is DevicePosture.BookPosture
    val isTabletop: Boolean get() = posture is DevicePosture.TabletopPosture

    val hingeHorizontalGap: Dp
        get() = when (val p = posture) {
            is DevicePosture.BookPosture -> p.hingeWidthDp.coerceAtLeast(16.dp)
            else -> 16.dp
        }

    val hingeVerticalGap: Dp
        get() = when (val p = posture) {
            is DevicePosture.TabletopPosture -> p.hingeHeightDp.coerceAtLeast(16.dp)
            else -> 12.dp
        }

    val leftPaneWeight: Float
        get() = when (val p = posture) {
            is DevicePosture.BookPosture -> p.leftFraction.coerceIn(0.42f, 0.62f)
            else -> if (widthClass == WindowWidthClass.EXPANDED) 0.56f else 0.52f
        }

    val topPaneWeight: Float
        get() = when (val p = posture) {
            is DevicePosture.TabletopPosture -> p.topFraction.coerceIn(0.40f, 0.60f)
            else -> 0.50f
        }
}

val LocalFoldableWindowInfo = staticCompositionLocalOf { FoldableWindowInfo() }

@Composable
fun rememberFoldableWindowInfo(): FoldableWindowInfo {
    val context = LocalContext.current
    val activity = context as? Activity
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current

    val widthDp = configuration.screenWidthDp.dp
    val heightDp = configuration.screenHeightDp.dp

    val windowLayoutInfo: WindowLayoutInfo? by produceState<WindowLayoutInfo?>(
        initialValue = null,
        key1 = activity,
    ) {
        if (activity != null) {
            WindowInfoTracker.getOrCreate(activity)
                .windowLayoutInfo(activity)
                .collect { value = it }
        }
    }

    val widthClass = when {
        widthDp >= 840.dp -> WindowWidthClass.EXPANDED
        widthDp >= 600.dp -> WindowWidthClass.MEDIUM
        else -> WindowWidthClass.COMPACT
    }

    val foldingFeature = windowLayoutInfo?.displayFeatures
        ?.filterIsInstance<FoldingFeature>()
        ?.firstOrNull()

    val posture: DevicePosture = when {
        foldingFeature != null &&
            foldingFeature.state == FoldingFeature.State.HALF_OPENED &&
            foldingFeature.orientation == FoldingFeature.Orientation.VERTICAL -> {
            val bounds = foldingFeature.bounds
            val hingeWidth = with(density) { bounds.width().toDp() }
            val totalWidthPx = with(density) { widthDp.toPx() }.coerceAtLeast(1f)
            val leftFrac = bounds.left / totalWidthPx
            DevicePosture.BookPosture(
                hingeWidthDp = hingeWidth,
                leftFraction = leftFrac,
                isSeparating = foldingFeature.isSeparating,
            )
        }

        foldingFeature != null &&
            foldingFeature.state == FoldingFeature.State.HALF_OPENED &&
            foldingFeature.orientation == FoldingFeature.Orientation.HORIZONTAL -> {
            val bounds = foldingFeature.bounds
            val hingeHeight = with(density) { bounds.height().toDp() }
            val totalHeightPx = with(density) { heightDp.toPx() }.coerceAtLeast(1f)
            val topFrac = bounds.top / totalHeightPx
            DevicePosture.TabletopPosture(
                hingeHeightDp = hingeHeight,
                topFraction = topFrac,
                isSeparating = foldingFeature.isSeparating,
            )
        }

        foldingFeature != null &&
            foldingFeature.isSeparating &&
            foldingFeature.orientation == FoldingFeature.Orientation.VERTICAL -> {
            val bounds = foldingFeature.bounds
            val hingeWidth = with(density) { bounds.width().toDp() }
            val totalWidthPx = with(density) { widthDp.toPx() }.coerceAtLeast(1f)
            DevicePosture.BookPosture(
                hingeWidthDp = hingeWidth,
                leftFraction = bounds.left / totalWidthPx,
                isSeparating = true,
            )
        }

        else -> DevicePosture.Normal
    }

    return FoldableWindowInfo(
        widthDp = widthDp,
        heightDp = heightDp,
        widthClass = widthClass,
        posture = posture,
    )
}
