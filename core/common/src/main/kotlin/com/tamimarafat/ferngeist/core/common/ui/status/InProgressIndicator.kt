package com.tamimarafat.ferngeist.core.common.ui.status

import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tamimarafat.ferngeist.core.common.R

/** A quiet, shared signal that an agent has a turn in progress, in the accent colour that means working. */
@Composable
fun InProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val description = stringResource(R.string.common_in_progress)
    CircularProgressIndicator(
        modifier = modifier.size(20.dp).semantics { contentDescription = description },
        color = color,
        strokeWidth = 2.dp,
    )
}
