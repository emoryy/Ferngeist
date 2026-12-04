package com.tamimarafat.ferngeist.core.common.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.tamimarafat.ferngeist.core.common.ui.GitSemanticColors

/** How far each surface container aims from the subtle surface towards the border colour. */
private const val CONTAINER_STEP = 0.2f
private const val CONTAINER_HIGH_STEP = 0.4f
private const val CONTAINER_HIGHEST_STEP = 0.6f

/** The legacy variant surface sits between the subtle and the inset surface, apart from every container. */
private const val SURFACE_VARIANT_STEP = 0.5f

/** Input and button outlines sit between the divider colour and muted text, so they read as controls. */
private const val OUTLINE_STEP = 0.5f

/** The danger colour's share in the error container, a tint like the attention one. */
private const val ERROR_TINT = 0.14f

/** WCAG's minimum for body text, and the step a blend backs off by until text meets it. */
private const val TEXT_CONTRAST = 4.5
private const val BACK_OFF = 0.02f
private const val LUMINANCE_OFFSET = 0.05

/**
 * Material's colour roles filled from a palette. Attention takes the tertiary roles and danger
 * the error roles, the places the app already uses for "waits for you" and failures. The fixed
 * roles, which the app does not use, keep Material's baseline for the mode.
 */
fun fernColorScheme(
    palette: FernPalette,
    dark: Boolean,
): ColorScheme {
    val c = palette.colors(dark)
    val texts = listOf(c.fg, c.muted)
    val baseline = if (dark) darkColorScheme() else lightColorScheme()
    return baseline.copy(
        primary = c.accent,
        onPrimary = c.onAccent,
        primaryContainer = c.accentSoft,
        onPrimaryContainer = c.fg,
        inversePrimary = palette.colors(!dark).accent,
        secondary = c.muted,
        onSecondary = c.canvas,
        secondaryContainer = legibleBlend(c.canvas, c.select, 1f, listOf(c.fg)),
        onSecondaryContainer = c.fg,
        tertiary = c.attention,
        onTertiary = c.canvas,
        tertiaryContainer = c.attentionSoft,
        onTertiaryContainer = c.attention,
        background = c.canvas,
        onBackground = c.fg,
        surface = c.canvas,
        onSurface = c.fg,
        // Its own value: Material picks a background's content colour by value, and a surface role
        // equal to this one would get muted content (and dark system bar icons on sheets).
        surfaceVariant = lerp(c.subtle, c.inset, SURFACE_VARIANT_STEP),
        onSurfaceVariant = c.muted,
        // No tonal elevation overlay: borders and the subtle surface separate layers.
        surfaceTint = Color.Transparent,
        inverseSurface = c.fg,
        inverseOnSurface = c.canvas,
        error = c.danger,
        onError = c.canvas,
        errorContainer = legibleBlend(c.canvas, c.danger, ERROR_TINT, listOf(c.danger)),
        onErrorContainer = c.danger,
        outline = lerp(c.border, c.muted, OUTLINE_STEP),
        outlineVariant = c.border,
        scrim = Color.Black,
        surfaceBright = if (dark) c.subtle else c.canvas,
        surfaceDim = c.inset,
        surfaceContainerLowest = if (dark) c.inset else c.canvas,
        surfaceContainerLow = c.subtle,
        surfaceContainer = legibleBlend(c.subtle, c.border, CONTAINER_STEP, texts),
        surfaceContainerHigh = legibleBlend(c.subtle, c.border, CONTAINER_HIGH_STEP, texts),
        surfaceContainerHighest = legibleBlend(c.subtle, c.border, CONTAINER_HIGHEST_STEP, texts),
    )
}

/**
 * The blend from [from] towards [to] at [fraction], backed off towards [from] until every one of
 * [texts] still meets text contrast on it. Some palettes put their muted text close to the limit,
 * so a fixed step would make it unreadable on the higher containers.
 */
private fun legibleBlend(
    from: Color,
    to: Color,
    fraction: Float,
    texts: List<Color>,
): Color =
    generateSequence(fraction) { it - BACK_OFF }
        .takeWhile { it > 0f }
        .map { lerp(from, to, it) }
        .firstOrNull { background -> texts.all { contrast(it, background) >= TEXT_CONTRAST } }
        ?: from

private fun contrast(
    first: Color,
    second: Color,
): Double {
    val a = first.luminance().toDouble()
    val b = second.luminance().toDouble()
    return (maxOf(a, b) + LUMINANCE_OFFSET) / (minOf(a, b) + LUMINANCE_OFFSET)
}

/** Git additions and deletions in the palette's success and danger colours, which already meet text contrast. */
fun fernGitSemanticColors(
    palette: FernPalette,
    dark: Boolean,
): GitSemanticColors {
    val c = palette.colors(dark)
    return GitSemanticColors(added = c.success, deleted = c.danger, neutral = c.muted)
}
