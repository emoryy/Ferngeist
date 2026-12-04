package com.tamimarafat.ferngeist.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography as MaterialTypography

/** Emphasis is one step heavier than the role's base weight, and at least semibold. */
private const val EMPHASIS_STEP = 100

private fun TextStyle.sized(
    size: TextUnit,
    line: TextUnit,
    weight: FontWeight,
) = copy(fontSize = size, lineHeight = line, fontWeight = weight, letterSpacing = 0.sp)

private fun TextStyle.emphasized() =
    copy(
        fontWeight =
            FontWeight(
                maxOf((fontWeight ?: FontWeight.Normal).weight + EMPHASIS_STEP, FontWeight.SemiBold.weight),
            ),
    )

/**
 * A dense scale in the system face: top bar titles 16 sp, list titles 15, body and messages 14,
 * previews and tool calls 13, metadata 12 (the smallest size). Tracking is zero throughout, as in
 * the design system the app follows. Display and headline roles are a step smaller than
 * Material's, since nothing in the app is a hero.
 */
private fun fernTypography(): MaterialTypography =
    with(MaterialTypography()) {
        val headlineLarge = headlineLarge.sized(24.sp, 30.sp, FontWeight.Normal)
        val headlineMedium = headlineMedium.sized(20.sp, 26.sp, FontWeight.Normal)
        val headlineSmall = headlineSmall.sized(18.sp, 24.sp, FontWeight.Medium)
        val titleLarge = titleLarge.sized(16.sp, 20.sp, FontWeight.SemiBold)
        val titleMedium = titleMedium.sized(15.sp, 20.sp, FontWeight.SemiBold)
        val titleSmall = titleSmall.sized(14.sp, 20.sp, FontWeight.SemiBold)
        val bodyLarge = bodyLarge.sized(14.sp, 20.sp, FontWeight.Normal)
        val bodyMedium = bodyMedium.sized(14.sp, 20.sp, FontWeight.Normal)
        val bodySmall = bodySmall.sized(13.sp, 18.sp, FontWeight.Normal)
        val labelLarge = labelLarge.sized(14.sp, 20.sp, FontWeight.Medium)
        val labelMedium = labelMedium.sized(12.sp, 16.sp, FontWeight.Medium)
        val labelSmall = labelSmall.sized(12.sp, 16.sp, FontWeight.Medium)
        copy(
            headlineLarge = headlineLarge,
            headlineMedium = headlineMedium,
            headlineSmall = headlineSmall,
            titleLarge = titleLarge,
            titleMedium = titleMedium,
            titleSmall = titleSmall,
            bodyLarge = bodyLarge,
            bodyMedium = bodyMedium,
            bodySmall = bodySmall,
            labelLarge = labelLarge,
            labelMedium = labelMedium,
            labelSmall = labelSmall,
            headlineLargeEmphasized = headlineLarge.emphasized(),
            headlineMediumEmphasized = headlineMedium.emphasized(),
            headlineSmallEmphasized = headlineSmall.emphasized(),
            titleLargeEmphasized = titleLarge.emphasized(),
            titleMediumEmphasized = titleMedium.emphasized(),
            titleSmallEmphasized = titleSmall.emphasized(),
            bodyLargeEmphasized = bodyLarge.emphasized(),
            bodyMediumEmphasized = bodyMedium.emphasized(),
            bodySmallEmphasized = bodySmall.emphasized(),
            labelLargeEmphasized = labelLarge.emphasized(),
            labelMediumEmphasized = labelMedium.emphasized(),
            labelSmallEmphasized = labelSmall.emphasized(),
        )
    }

val appTypography: MaterialTypography = fernTypography()
