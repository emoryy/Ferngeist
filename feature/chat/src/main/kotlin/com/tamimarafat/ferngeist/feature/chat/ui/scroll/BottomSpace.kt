package com.tamimarafat.ferngeist.feature.chat.ui.scroll

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

/** The list's bottom padding in px, eased, and reported to [scroll] so the end is held while it moves. */
@Composable
internal fun rememberBottomPadding(
    scroll: ChatScrollHandle,
    bottomPadding: Dp,
): Int {
    val px = easedBottomPx(with(LocalDensity.current) { bottomPadding.roundToPx() })
    SideEffect { scroll.onBottomPadding(px) }
    return px
}

/** A bottom padding change bigger than this in one frame is a step to ease, not the keyboard moving. */
private val bottomStep = 48.dp

/**
 * [targetPx], with a step eased in: the composer reports its resting height the moment it expands
 * or collapses, and landing that in one frame jumps the transcript (or, shrinking, the list clamps
 * it down at once). Smaller per-frame changes, the keyboard's inset, pass straight through so the
 * list keeps pace with it. Eased with the composer's own spec, so both move together.
 */
@Composable
private fun easedBottomPx(targetPx: Int): Int {
    val stepPx = with(LocalDensity.current) { bottomStep.toPx() }
    val shown = remember { Animatable(targetPx.toFloat()) }
    // Plain holder: survives the effect being restarted, which cancels the animation mid-way.
    val easing = remember { booleanArrayOf(false) }
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(targetPx) {
        if (easing[0] || abs(targetPx - shown.value) > stepPx) {
            easing[0] = true
            shown.animateTo(targetPx.toFloat(), spec)
            easing[0] = false
        } else {
            shown.snapTo(targetPx.toFloat())
        }
    }
    return if (easing[0] || abs(targetPx - shown.value) > stepPx) shown.value.roundToInt() else targetPx
}

/** The bottom spacer leaves room for the keyboard and composer, eased together with them. */
@Composable
internal fun BottomSpacer(px: Int) {
    Spacer(modifier = Modifier.height(with(LocalDensity.current) { px.toDp() }))
}

internal const val BOTTOM_SPACER_KEY = "__chat_bottom_spacer"
