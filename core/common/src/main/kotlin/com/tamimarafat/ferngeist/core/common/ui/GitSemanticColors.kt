package com.tamimarafat.ferngeist.core.common.ui

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.tamimarafat.ferngeist.core.common.ui.theme.FernPalette
import com.tamimarafat.ferngeist.core.common.ui.theme.fernGitSemanticColors

/** Colours for git semantics: green for additions and red for deletions in every palette. */
data class GitSemanticColors(
    /** Added lines / added files. */
    val added: Color,
    /** Deleted lines / deleted files. */
    val deleted: Color,
    /** Neutral tone for untracked/renamed/misc status. */
    val neutral: Color,
)

val localGitSemanticColors = staticCompositionLocalOf { fernGitSemanticColors(FernPalette.PRIMER, dark = false) }
