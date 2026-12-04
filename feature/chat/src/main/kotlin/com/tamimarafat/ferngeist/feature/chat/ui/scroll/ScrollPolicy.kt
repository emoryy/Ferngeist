package com.tamimarafat.ferngeist.feature.chat.ui.scroll

/**
 * The transcript follows its end the way a messenger does: a reader at the end sees everything that
 * arrives (new messages, streaming text, tool rails), whoever started the turn; a reader who scrolls
 * away is left in place until they come back to the end or press the jump button.
 */
internal data class ScrollPolicy(
    val following: Boolean = true,
    val readerScrolled: Boolean = false,
    val reachedEnd: Boolean = false,
    val easing: Boolean = false,
    val restorePending: Boolean = false,
) {
    fun followsRail(activeRails: Int): Boolean = activeRails > 0 && !readerScrolled && !easing && !restorePending

    /** At the end, growth is followed: a live turn's content, or the distance a smoothed jump still has to go. */
    fun followsEnd(
        live: Boolean,
        endPending: Boolean = false,
    ): Boolean = following && (live || endPending) && !easing && !restorePending

    fun owned(
        live: Boolean,
        activeRails: Int,
        endPending: Boolean = false,
    ): Boolean = easing || restorePending || followsRail(activeRails) || followsEnd(live, endPending)

    fun on(event: ScrollEvent): ScrollPolicy =
        when (event) {
            ScrollEvent.Sent -> copy(readerScrolled = false, reachedEnd = false, following = true)
            is ScrollEvent.Released ->
                copy(
                    readerScrolled = true,
                    following = false,
                    reachedEnd = reachedEnd && event.towardEnd,
                )
            ScrollEvent.ReachedEnd -> copy(reachedEnd = true)
            ScrollEvent.JumpedToBottom -> copy(following = true)
            is ScrollEvent.Rested -> rested(event)
            is ScrollEvent.Easing -> copy(easing = event.active)
            is ScrollEvent.RestorePending -> copy(restorePending = event.pending)
            is ScrollEvent.Restored -> copy(following = event.isFollowing, restorePending = false)
        }

    private fun rested(event: ScrollEvent.Rested): ScrollPolicy {
        // Streaming may move the end away after the reader touched it but before their scroll rests.
        val touchedEnd = event.live && readerScrolled && reachedEnd
        return copy(
            following = event.atEnd || touchedEnd,
            reachedEnd = reachedEnd && event.atEnd,
        )
    }
}

internal val ScrollPolicy.inCharge: Boolean get() = following && !easing && !restorePending

internal val ScrollPolicy.allowsJumpButton: Boolean get() = !easing

/** The end is held in its own measure: the keyboard or composer moving under it, or a new message. */
internal val ScrollPolicy.holdsEnd: Boolean get() = inCharge

/**
 * A new message is placed at the end in its own measure once nothing streams, and on opening a chat,
 * even mid-reply. While a reply streams, the follow loop eases to the end instead.
 */
internal fun ScrollPolicy.followsAppend(
    opening: Boolean,
    live: Boolean,
): Boolean = holdsEnd && (opening || !live)

internal sealed interface ScrollEvent {
    data object Sent : ScrollEvent

    data class Released(
        val towardEnd: Boolean,
    ) : ScrollEvent

    data object ReachedEnd : ScrollEvent

    data object JumpedToBottom : ScrollEvent

    data class Rested(
        val atEnd: Boolean,
        val live: Boolean,
    ) : ScrollEvent

    data class Easing(
        val active: Boolean,
    ) : ScrollEvent

    data class RestorePending(
        val pending: Boolean,
    ) : ScrollEvent

    data class Restored(
        val isFollowing: Boolean,
    ) : ScrollEvent
}
