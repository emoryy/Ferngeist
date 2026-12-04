package com.tamimarafat.ferngeist.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalTonalElevationEnabled
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import com.tamimarafat.ferngeist.core.common.ui.localGitSemanticColors
import com.tamimarafat.ferngeist.core.common.ui.localSyntaxColors
import com.tamimarafat.ferngeist.core.common.ui.syntaxColorsFor
import com.tamimarafat.ferngeist.core.common.ui.theme.FernPalette
import com.tamimarafat.ferngeist.core.common.ui.theme.fernColorScheme
import com.tamimarafat.ferngeist.core.common.ui.theme.fernGitSemanticColors

private val controlShape = RoundedCornerShape(4.dp)
private val surfaceShape = RoundedCornerShape(6.dp)

/** Small radii only: 4 dp for controls and chips, 6 dp for cards, sheets and dialogs. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val fernShapes =
    Shapes(
        extraSmall = controlShape,
        small = controlShape,
        medium = surfaceShape,
        large = surfaceShape,
        extraLarge = surfaceShape,
        largeIncreased = surfaceShape,
        extraLargeIncreased = surfaceShape,
        extraExtraLarge = surfaceShape,
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FerngeistTheme(
    palette: FernPalette,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(palette, darkTheme) { fernColorScheme(palette, darkTheme) }
    val gitSemanticColors = remember(palette, darkTheme) { fernGitSemanticColors(palette, darkTheme) }
    val syntaxColors = remember(colorScheme) { syntaxColorsFor(colorScheme) }

    CompositionLocalProvider(
        localGitSemanticColors provides gitSemanticColors,
        localSyntaxColors provides syntaxColors,
        // Layers are told apart by borders and surface colours, never by a tint that grows with elevation.
        LocalTonalElevationEnabled provides false,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            // Motion only answers an action, with standard easing: no springs that overshoot.
            motionScheme = MotionScheme.standard(),
            shapes = fernShapes,
            typography = appTypography,
            content = content,
        )
    }
}
