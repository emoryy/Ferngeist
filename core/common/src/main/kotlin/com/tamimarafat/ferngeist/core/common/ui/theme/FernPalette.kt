@file:Suppress("MagicNumber") // the palettes' colour values

package com.tamimarafat.ferngeist.core.common.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * One mode of a palette. Every palette fills the same roles, so a colour means the same thing in
 * each: accent for working and selection, success for idle, attention for "waits for you",
 * danger for failures. Text roles already meet 4.5:1 on [canvas]; where a source palette was too
 * light or too dark for that, its colour is shifted with the hue kept.
 */
internal data class PaletteColors(
    val canvas: Color,
    val subtle: Color,
    val inset: Color,
    val fg: Color,
    val muted: Color,
    val border: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val select: Color,
    val success: Color,
    val attention: Color,
    val attentionSoft: Color,
    val danger: Color,
)

/** The colour themes to pick from, each from a well-known developer palette, light and dark. */
enum class FernPalette(
    /** A proper name, the same in every language. */
    val displayName: String,
    internal val light: PaletteColors,
    internal val dark: PaletteColors,
) {
    PRIMER(
        displayName = "Primer",
        light =
            PaletteColors(
                canvas = Color(0xFFFFFFFF),
                subtle = Color(0xFFF6F8FA),
                inset = Color(0xFFEFF2F5),
                fg = Color(0xFF1F2328),
                muted = Color(0xFF59636E),
                border = Color(0xFFD1D9E0),
                accent = Color(0xFF0969DA),
                onAccent = Color(0xFFFFFFFF),
                accentSoft = Color(0xFFE1EDFB),
                select = Color(0xFFDDEAFA),
                success = Color(0xFF197B35),
                attention = Color(0xFFB74A00),
                attentionSoft = Color(0xFFF8EDE6),
                danger = Color(0xFFD1242F),
            ),
        dark =
            PaletteColors(
                canvas = Color(0xFF0D1117),
                subtle = Color(0xFF151B23),
                inset = Color(0xFF010409),
                fg = Color(0xFFF0F6FC),
                muted = Color(0xFF9198A1),
                border = Color(0xFF3D444D),
                accent = Color(0xFF4493F8),
                onAccent = Color(0xFF0D1117),
                accentSoft = Color(0xFF16263B),
                select = Color(0xFF182B44),
                success = Color(0xFF3FB950),
                attention = Color(0xFFF0883E),
                attentionSoft = Color(0xFF31241D),
                danger = Color(0xFFF85149),
            ),
    ),
    CATPPUCCIN(
        displayName = "Catppuccin",
        light =
            PaletteColors(
                canvas = Color(0xFFEFF1F5),
                subtle = Color(0xFFE6E9EF),
                inset = Color(0xFFDCE0E8),
                fg = Color(0xFF4C4F69),
                muted = Color(0xFF5E6170),
                border = Color(0xFFBCC0CC),
                accent = Color(0xFF0A54E6),
                onAccent = Color(0xFFFFFFFF),
                accentSoft = Color(0xFFD4DEF3),
                select = Color(0xFFCFDBF3),
                success = Color(0xFF2A701F),
                attention = Color(0xFFA93C01),
                attentionSoft = Color(0xFFE8DFDD),
                danger = Color(0xFFC30F36),
            ),
        dark =
            PaletteColors(
                canvas = Color(0xFF1E1E2E),
                subtle = Color(0xFF181825),
                inset = Color(0xFF11111B),
                fg = Color(0xFFCDD6F4),
                muted = Color(0xFFA6ADC8),
                border = Color(0xFF45475A),
                accent = Color(0xFF89B4FA),
                onAccent = Color(0xFF11111B),
                accentSoft = Color(0xFF2F364F),
                select = Color(0xFF333C57),
                success = Color(0xFFA6E3A1),
                attention = Color(0xFFFAB387),
                attentionSoft = Color(0xFF41363C),
                danger = Color(0xFFF38BA8),
            ),
    ),
    GRUVBOX(
        displayName = "Gruvbox",
        light =
            PaletteColors(
                canvas = Color(0xFFFBF1C7),
                subtle = Color(0xFFF2E5BC),
                inset = Color(0xFFEBDBB2),
                fg = Color(0xFF3C3836),
                muted = Color(0xFF675D56),
                border = Color(0xFFD5C4A1),
                accent = Color(0xFF076678),
                onAccent = Color(0xFFFBF1C7),
                accentSoft = Color(0xFFDEE0BE),
                select = Color(0xFFD9DEBC),
                success = Color(0xFF605F0A),
                attention = Color(0xFFAA3803),
                attentionSoft = Color(0xFFF3DEB3),
                danger = Color(0xFF9D0006),
            ),
        dark =
            PaletteColors(
                canvas = Color(0xFF282828),
                subtle = Color(0xFF32302F),
                inset = Color(0xFF1D2021),
                fg = Color(0xFFEBDBB2),
                muted = Color(0xFFA89984),
                border = Color(0xFF504945),
                accent = Color(0xFF83A598),
                onAccent = Color(0xFF282828),
                accentSoft = Color(0xFF373C3A),
                select = Color(0xFF3A413E),
                success = Color(0xFFB8BB26),
                attention = Color(0xFFFE8019),
                attentionSoft = Color(0xFF4A3626),
                danger = Color(0xFFFB6C5C),
            ),
    ),
    TOKYO_NIGHT(
        displayName = "Tokyo Night",
        light =
            PaletteColors(
                canvas = Color(0xFFE1E2E7),
                subtle = Color(0xFFD5D6DB),
                inset = Color(0xFFD0D1D6),
                fg = Color(0xFF3154A7),
                muted = Color(0xFF455690),
                border = Color(0xFFA8AECB),
                accent = Color(0xFF1356AC),
                onAccent = Color(0xFFFFFFFF),
                accentSoft = Color(0xFFC8D1E0),
                select = Color(0xFFC4CEDF),
                success = Color(0xFF445F2B),
                attention = Color(0xFF894400),
                attentionSoft = Color(0xFFD8D2D0),
                danger = Color(0xFFB10A37),
            ),
        dark =
            PaletteColors(
                canvas = Color(0xFF1A1B26),
                subtle = Color(0xFF16161E),
                inset = Color(0xFF13141C),
                fg = Color(0xFFC0CAF5),
                muted = Color(0xFFA9B1D6),
                border = Color(0xFF3B4261),
                accent = Color(0xFF7AA2F7),
                onAccent = Color(0xFF1A1B26),
                accentSoft = Color(0xFF293147),
                select = Color(0xFF2D3650),
                success = Color(0xFF9ECE6A),
                attention = Color(0xFFFF9E64),
                attentionSoft = Color(0xFF3F3030),
                danger = Color(0xFFF7768E),
            ),
    ),
    ONE(
        displayName = "Atom One",
        light =
            PaletteColors(
                canvas = Color(0xFFFAFAFA),
                subtle = Color(0xFFF0F0F1),
                inset = Color(0xFFE9E9EB),
                fg = Color(0xFF383A42),
                muted = Color(0xFF63666E),
                border = Color(0xFFD4D4D6),
                accent = Color(0xFF0E5AF2),
                onAccent = Color(0xFFFFFFFF),
                accentSoft = Color(0xFFDEE7F9),
                select = Color(0xFFD9E4F9),
                success = Color(0xFF347233),
                attention = Color(0xFF8A5F01),
                attentionSoft = Color(0xFFEFEAE1),
                danger = Color(0xFFC32B1F),
            ),
        dark =
            PaletteColors(
                canvas = Color(0xFF282C34),
                subtle = Color(0xFF21252B),
                inset = Color(0xFF1E2227),
                fg = Color(0xFFABB2BF),
                muted = Color(0xFF8E95A0),
                border = Color(0xFF3E4451),
                accent = Color(0xFF61AFEF),
                onAccent = Color(0xFF282C34),
                accentSoft = Color(0xFF314152),
                select = Color(0xFF334659),
                success = Color(0xFF98C379),
                attention = Color(0xFFE5C07B),
                attentionSoft = Color(0xFF46443F),
                danger = Color(0xFFE2747D),
            ),
    ),
    ;

    internal fun colors(dark: Boolean): PaletteColors = if (dark) this.dark else light
}
