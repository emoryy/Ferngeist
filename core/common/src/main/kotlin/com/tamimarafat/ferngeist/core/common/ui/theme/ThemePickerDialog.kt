package com.tamimarafat.ferngeist.core.common.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tamimarafat.ferngeist.core.common.R
import com.tamimarafat.ferngeist.core.common.ui.handCursor

/** Light or dark, then the palette; a pick applies at once, so the screen behind shows it before the dialog closes. */
@Composable
fun ThemePickerDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember(context) { ThemePreferences(context) }
    val choice = preferences.choice.collectAsState(initial = null).value ?: return
    val dark = choice.mode.isDark()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.common_theme)) },
        text = {
            Column {
                ModeRow(selected = choice.mode, onSelect = preferences::setMode)
                Column(Modifier.padding(top = 8.dp).selectableGroup()) {
                    FernPalette.entries.forEach { palette ->
                        PaletteRow(
                            palette = palette,
                            selected = palette == choice.palette,
                            dark = dark,
                            onClick = { preferences.setPalette(palette) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.handCursor()) {
                Text(stringResource(R.string.common_done))
            }
        },
    )
}

@Composable
private fun ModeRow(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    val modes = ThemeMode.entries
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = mode == selected,
                onClick = { onSelect(mode) },
                shape =
                    SegmentedButtonDefaults.itemShape(
                        index,
                        modes.size,
                        baseShape = MaterialTheme.shapes.extraSmall,
                    ),
                icon = {},
                modifier = Modifier.handCursor(),
            ) {
                Text(stringResource(mode.label()))
            }
        }
    }
}

private fun ThemeMode.label(): Int =
    when (this) {
        ThemeMode.SYSTEM -> R.string.common_theme_mode_system
        ThemeMode.LIGHT -> R.string.common_theme_mode_light
        ThemeMode.DARK -> R.string.common_theme_mode_dark
    }

@Composable
private fun PaletteRow(
    palette: FernPalette,
    selected: Boolean,
    dark: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
                .handCursor(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = palette.displayName, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        PaletteSwatches(palette.colors(dark))
    }
}

/** Background, accent and the three status colours, in the light or dark mode the app shows. */
@Composable
private fun PaletteSwatches(colors: PaletteColors) {
    val shape = MaterialTheme.shapes.extraSmall
    val outline = MaterialTheme.colorScheme.outlineVariant
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        listOf(colors.canvas, colors.accent, colors.success, colors.attention, colors.danger).forEach { color ->
            Box(Modifier.size(16.dp).background(color, shape).border(1.dp, outline, shape))
        }
    }
}
