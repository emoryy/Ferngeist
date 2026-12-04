package com.tamimarafat.ferngeist.feature.chat.ui.message

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tamimarafat.ferngeist.core.common.ui.handCursor
import com.tamimarafat.ferngeist.core.model.CompactionDisplay
import com.tamimarafat.ferngeist.feature.chat.IncrementalMarkdown
import com.tamimarafat.ferngeist.feature.chat.R
import com.tamimarafat.ferngeist.feature.chat.ui.FoldBody
import com.tamimarafat.ferngeist.feature.chat.ui.RenderedMarkdown

private const val CHEVRON_OPEN_DEGREES = 90f

/**
 * Where the agent compacted its context: a divider line with the compaction's state, which
 * unfolds to the summary the agent kept. Folded by default, since the summary is long and was
 * written for the agent.
 */
@Composable
internal fun CompactionBlock(
    compaction: CompactionDisplay,
    foldsInFlight: MutableIntState,
    modifier: Modifier = Modifier,
) {
    val hasDetail = compaction.summary != null || compaction.error != null
    var open by rememberSaveable { mutableStateOf(false) }
    val failed = compaction.status == CompactionDisplay.Status.FAILED
    val labelColor = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
    val rotation by animateFloatAsState(
        targetValue = if (open) CHEVRON_OPEN_DEGREES else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "compactionChevron",
    )
    val toggleLabel =
        stringResource(if (open) R.string.chat_compaction_hide_summary else R.string.chat_compaction_show_summary)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (hasDetail) {
                            Modifier
                                .handCursor()
                                .clickable(onClickLabel = toggleLabel, role = Role.Button) { open = !open }
                        } else {
                            Modifier
                        },
                    ).padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (hasDetail) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = labelColor,
                    modifier = Modifier.size(16.dp).graphicsLayer { rotationZ = rotation },
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = stringResource(compaction.status.label()),
                style = MaterialTheme.typography.bodySmall,
                color = labelColor,
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f).padding(start = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
        if (hasDetail) {
            FoldBody(open = open, foldsInFlight = foldsInFlight) {
                CompactionDetail(compaction)
            }
        }
    }
}

@Composable
private fun CompactionDetail(compaction: CompactionDisplay) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            compaction.error?.let { error ->
                Text(text = error, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }
            compaction.summary?.let { summary ->
                // Parsed only once unfolded: the block's body composes only while it is open.
                val markdown = remember { IncrementalMarkdown() }
                val document = remember(summary) { markdown.update(summary).let { markdown.document } }
                RenderedMarkdown(text = summary, document = document)
            }
        }
    }
}

@StringRes
private fun CompactionDisplay.Status.label(): Int =
    when (this) {
        CompactionDisplay.Status.IN_PROGRESS -> R.string.chat_compaction_in_progress
        CompactionDisplay.Status.COMPLETED -> R.string.chat_compaction_completed
        CompactionDisplay.Status.FAILED -> R.string.chat_compaction_failed
        CompactionDisplay.Status.CANCELLED -> R.string.chat_compaction_cancelled
    }
