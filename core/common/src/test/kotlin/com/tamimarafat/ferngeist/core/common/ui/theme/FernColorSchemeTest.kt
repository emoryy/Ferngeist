package com.tamimarafat.ferngeist.core.common.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.contentColorFor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

/** WCAG's minimum for body text. */
private const val TEXT_CONTRAST = 4.5

class FernColorSchemeTest {
    /** Text roles and the backgrounds the app draws them on. */
    private val textPairs: List<Pair<String, (ColorScheme) -> Pair<Color, Color>>> =
        listOf(
            "onPrimary on primary" to { s -> s.onPrimary to s.primary },
            "onSurface on surface" to { s -> s.onSurface to s.surface },
            "onSurfaceVariant on surface" to { s -> s.onSurfaceVariant to s.surface },
            "onSurfaceVariant on surfaceVariant" to { s -> s.onSurfaceVariant to s.surfaceVariant },
            "onSurface on surfaceContainerHighest" to { s -> s.onSurface to s.surfaceContainerHighest },
            "onSurfaceVariant on surfaceContainerHighest" to { s -> s.onSurfaceVariant to s.surfaceContainerHighest },
            "onPrimaryContainer on primaryContainer" to { s -> s.onPrimaryContainer to s.primaryContainer },
            "onSecondaryContainer on secondaryContainer" to { s -> s.onSecondaryContainer to s.secondaryContainer },
            "attention on surface" to { s -> s.tertiary to s.surface },
            "attention on its tint" to { s -> s.onTertiaryContainer to s.tertiaryContainer },
            "danger on surface" to { s -> s.error to s.surface },
            "onError on error" to { s -> s.onError to s.error },
            "danger on its tint" to { s -> s.onErrorContainer to s.errorContainer },
            "inverseOnSurface on inverseSurface" to { s -> s.inverseOnSurface to s.inverseSurface },
        )

    @Test
    fun `every palette keeps its text legible in light and dark`() {
        val failures =
            FernPalette.entries.flatMap { palette ->
                listOf(false, true).flatMap { dark ->
                    val scheme = fernColorScheme(palette, dark)
                    textPairs.mapNotNull { (name, pick) ->
                        val (text, background) = pick(scheme)
                        val ratio = contrast(text, background)
                        "$palette ${if (dark) "dark" else "light"}: $name %.2f"
                            .format(Locale.ROOT, ratio)
                            .takeIf { ratio < TEXT_CONTRAST }
                    }
                }
            }

        assertEquals(emptyList<String>(), failures)
    }

    /**
     * Material looks a background's content colour up by value. A container that shares its value
     * with a role earlier in that lookup takes the wrong content colour: sheets then drew muted text
     * and asked for dark system bar icons in dark mode.
     */
    @Test
    fun `every surface role takes the surface content colour`() {
        val failures =
            FernPalette.entries.flatMap { palette ->
                listOf(false, true).flatMap { dark ->
                    val scheme = fernColorScheme(palette, dark)
                    listOf(
                        "surface" to scheme.surface,
                        "surfaceBright" to scheme.surfaceBright,
                        "surfaceDim" to scheme.surfaceDim,
                        "surfaceContainerLowest" to scheme.surfaceContainerLowest,
                        "surfaceContainerLow" to scheme.surfaceContainerLow,
                        "surfaceContainer" to scheme.surfaceContainer,
                        "surfaceContainerHigh" to scheme.surfaceContainerHigh,
                        "surfaceContainerHighest" to scheme.surfaceContainerHighest,
                    ).filter { (_, background) -> scheme.contentColorFor(background) != scheme.onSurface }
                        .map { (name, _) -> "$palette ${if (dark) "dark" else "light"}: $name" }
                }
            }

        assertEquals(emptyList<String>(), failures)
    }

    @Test
    fun `git additions and deletions are legible on the surface`() {
        val failures =
            FernPalette.entries.flatMap { palette ->
                listOf(false, true).flatMap { dark ->
                    val surface = fernColorScheme(palette, dark).surface
                    val git = fernGitSemanticColors(palette, dark)
                    listOf("added" to git.added, "deleted" to git.deleted)
                        .filter { (_, color) -> contrast(color, surface) < TEXT_CONTRAST }
                        .map { (name, _) -> "$palette ${if (dark) "dark" else "light"}: $name" }
                }
            }

        assertEquals(emptyList<String>(), failures)
    }

    private fun contrast(
        first: Color,
        second: Color,
    ): Double {
        val a = first.luminance().toDouble()
        val b = second.luminance().toDouble()
        return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
    }
}
