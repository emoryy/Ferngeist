package com.tamimarafat.ferngeist.feature.chat.ui.scroll

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import com.tamimarafat.ferngeist.feature.chat.ui.localActiveRails
import com.tamimarafat.ferngeist.feature.chat.ui.transcript.TranscriptRows
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlin.math.abs

/**
 * The transcript's scroll model, see [ScrollPolicy]: a reader at the end follows everything that
 * arrives, a sent prompt brings the reader to the end, and a reader's scroll away from the end stops
 * the follow until they return to it or press the jump button. The list also moves to open a chat at
 * its end, to keep the end in view while the keyboard or composer moves, for the jump buttons, and for
 * a live tool rail the reader has not scrolled away from.
 */
internal class ChatScrollHandle(
    val listState: LazyListState,
) {
    /** Owns following and reader release; a jump ease or pending restore owns the list meanwhile. */
    private var policy by mutableStateOf(ScrollPolicy())
    val following: Boolean by derivedStateOf { policy.following }

    /** Open, live tool rails; see [localActiveRails]. */
    val activeRails = mutableIntStateOf(0)

    private var transcriptRows: TranscriptRows? by mutableStateOf(null)
    internal var rows: TranscriptRows?
        get() = transcriptRows
        set(value) {
            val opening = transcriptRows?.turns.isNullOrEmpty()
            // The newest message, not the newest turn: a reply can land in the last turn. Loading
            // older leaves it unchanged, so that keeps its anchor.
            val appended = value?.lastMessageId != transcriptRows?.lastMessageId
            transcriptRows = value
            if (appended && policy.followsAppend(opening, live)) listState.requestScrollToItem(endIndexHint)
        }

    internal var restorePending: Boolean
        get() = policy.restorePending
        set(pending) {
            policy = policy.on(ScrollEvent.RestorePending(pending))
        }

    /**
     * A restore applies once: every snapshot after it is this handle's own, mirrored back through
     * the view model, and restoring one would yank the reader to where they were a second ago.
     */
    internal var restoreConsumed = false

    /** A reply streaming, or text still revealing: its new rows are not followed either. */
    internal var live by mutableStateOf(false)
    internal var relatchPx by mutableFloatStateOf(0f)

    /**
     * At or past the last index; the measure clamps it onto the bottom spacer.
     * A position request, not a scroll delta: it is applied in this frame's measure, after the
     * content grew, so the end never trails a frame behind.
     */
    private val endIndexHint: Int get() = rows?.endIndex ?: 0
    private var bottomPaddingPx = -1
    private val distanceToEnd: Float get() = listState.distanceToBottom(bottomPaddingPx.takeIf { it >= 0 })
    private val endPending: Boolean get() = distanceToEnd > PIN_EPSILON_PX

    val userScrollDetector: NestedScrollConnection =
        object : NestedScrollConnection {
            override fun onPreScroll(
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                // Programmatic scrolls never come through here, so any user input is the reader's.
                if (source == NestedScrollSource.UserInput && abs(available.y) > PIN_EPSILON_PX) {
                    policy = policy.on(ScrollEvent.Released(towardEnd = available.y < 0))
                }
                return Offset.Zero
            }
        }

    val showJumpToBottom: State<Boolean> =
        derivedStateOf {
            policy.allowsJumpButton && distanceToEnd > relatchPx
        }

    /**
     * Called from composition with the list's bottom padding. The keyboard and the composer move it
     * frame by frame; at the end, each move is pinned in its own measure so the last line stays above
     * them.
     */
    fun onBottomPadding(px: Int) {
        if (px != bottomPaddingPx && policy.holdsEnd) listState.requestScrollToItem(endIndexHint)
        bottomPaddingPx = px
    }

    fun onSendMessage() {
        policy = policy.on(ScrollEvent.Sent)
    }

    suspend fun jumpToTop() {
        policy = policy.on(ScrollEvent.Released(towardEnd = false))
        ease { listState.easeScrollToTop() }
    }

    suspend fun jumpToBottom() {
        ease { listState.easeScrollToBottom() }
        policy = policy.on(ScrollEvent.JumpedToBottom)
    }

    suspend fun jumpToItem(index: Int) {
        policy = policy.on(ScrollEvent.Released(towardEnd = false))
        ease { listState.animateScrollToItem(index, 0) }
    }

    /** Follows the end while the reader is at it and something grows, or while a live tool rail runs. */
    suspend fun follow() {
        while (true) {
            snapshotFlow {
                policy.followsRail(
                    activeRails.intValue,
                ) ||
                    policy.followsEnd(live, endPending)
            }.first { it }
            followRail()
        }
    }

    /** Eases to the end frame by frame until neither a rail nor the end needs following. */
    private suspend fun followRail() {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            if (!policy.followsRail(activeRails.intValue) && !policy.followsEnd(live, endPending)) break
            val dt = ((now - last) / NANOS_PER_SECOND).coerceAtMost(MAX_FRAME_SECONDS)
            last = now
            // Ease both new rows and ordinary growth: pinning near the end steps by each revealed line.
            listState.glideFrame(distanceToEnd, dt)
        }
    }

    /** Sets [following] from where a scroll comes to rest: at (or near) the end, or away from it. */
    suspend fun relatch() {
        snapshotFlow {
            val ours = policy.owned(live, activeRails.intValue, endPending)
            if (ours || listState.isScrollInProgress) {
                null
            } else {
                distanceToEnd <= relatchPx
            }
        }.filterNotNull().collect {
            policy = policy.on(ScrollEvent.Rested(atEnd = it, live = live))
        }
    }

    suspend fun watchEnd() {
        snapshotFlow {
            listState.isScrollInProgress && distanceToEnd <= PIN_EPSILON_PX
        }.collect { atEnd ->
            if (atEnd) policy = policy.on(ScrollEvent.ReachedEnd)
        }
    }

    private suspend fun ease(animation: suspend () -> Unit) {
        policy = policy.on(ScrollEvent.Easing(active = true))
        try {
            animation()
        } finally {
            policy = policy.on(ScrollEvent.Easing(active = false))
        }
    }

    /**
     * Two-pass: the first scrollToItem positions the index, but layout may not have settled yet.
     * [offset] is read per pass: it is re-anchored to the turn top when the viewport width changed
     * (fold, rotate, multi-window), because item heights re-flowed.
     */
    internal suspend fun restore(
        index: Int,
        offset: () -> Int,
        isFollowing: Boolean,
    ) {
        try {
            repeat(2) {
                withFrameNanos { }
                listState.scrollToItem(index, offset())
            }
            policy = policy.on(ScrollEvent.Restored(isFollowing))
        } finally {
            // A drag can cancel the restore's scroll; left pending, following could never resume.
            restorePending = false
            restoreConsumed = true
        }
    }

    /** Loading older retains the turn being read, rather than the load-earlier control above it. */
    internal fun holdWindowAnchor(
        rows: TranscriptRows,
        messageId: String,
        offset: Int,
    ) {
        rows.rowOfMessage(messageId)?.let { listState.requestScrollToItem(it, -offset) }
    }
}
