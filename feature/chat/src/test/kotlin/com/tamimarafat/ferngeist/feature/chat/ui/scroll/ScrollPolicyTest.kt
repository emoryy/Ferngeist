package com.tamimarafat.ferngeist.feature.chat.ui.scroll

import com.tamimarafat.ferngeist.feature.chat.ui.scroll.ScrollEvent.Easing
import com.tamimarafat.ferngeist.feature.chat.ui.scroll.ScrollEvent.JumpedToBottom
import com.tamimarafat.ferngeist.feature.chat.ui.scroll.ScrollEvent.ReachedEnd
import com.tamimarafat.ferngeist.feature.chat.ui.scroll.ScrollEvent.Released
import com.tamimarafat.ferngeist.feature.chat.ui.scroll.ScrollEvent.Rested
import com.tamimarafat.ferngeist.feature.chat.ui.scroll.ScrollEvent.RestorePending
import com.tamimarafat.ferngeist.feature.chat.ui.scroll.ScrollEvent.Restored
import com.tamimarafat.ferngeist.feature.chat.ui.scroll.ScrollEvent.Sent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrollPolicyTest {
    private val up = Released(towardEnd = false)
    private val down = Released(towardEnd = true)

    private fun policy(vararg events: ScrollEvent) = events.fold(ScrollPolicy()) { policy, event -> policy.on(event) }

    @Test
    fun `a reader at the end follows a live turn, whoever started it`() {
        assertTrue(policy().followsEnd(live = true))
        assertFalse(policy().followsEnd(live = false))
    }

    @Test
    fun `a send brings a reader who scrolled away back to following`() {
        val policy = policy(up, Sent)
        assertTrue(policy.inCharge && policy.followsEnd(live = true))
    }

    @Test
    fun `a reader's scroll stops the follow`() {
        val policy = policy(Sent, up)
        assertFalse(policy.inCharge || policy.followsEnd(live = true) || policy.followsRail(1))
    }

    @Test
    fun `a live rail is followed only while one is open`() {
        assertTrue(policy(Sent).followsRail(1))
        assertFalse(policy(Sent).followsRail(0))
    }

    @Test
    fun `jump to bottom follows the end again`() {
        assertTrue(policy(up, JumpedToBottom).followsEnd(live = true))
        assertTrue("a smoothed jump still drains to the end", policy(up, JumpedToBottom).followsEnd(false, true))
    }

    @Test
    fun `resting at or near the end mid-turn follows again`() {
        assertTrue(policy(down, Rested(atEnd = true, live = true)).followsEnd(live = true))
    }

    @Test
    fun `touching the end still follows when content grows away before rest`() {
        val policy = policy(down, ReachedEnd, Rested(atEnd = false, live = true))
        assertTrue(policy.followsEnd(live = true))
        assertTrue(policy.inCharge)
    }

    @Test
    fun `scrolling back up after touching the end does not follow`() {
        assertFalse(policy(down, ReachedEnd, up, Rested(atEnd = false, live = true)).followsEnd(live = true))
    }

    @Test
    fun `resting away from the end stops following`() {
        assertFalse(policy(Rested(atEnd = false, live = true)).inCharge)
    }

    @Test
    fun `a send during a jump ease follows once the ease ends`() {
        val waiting = policy(Easing(active = true), Sent)
        assertFalse(waiting.inCharge)
        assertTrue(waiting.on(Easing(active = false)).let { it.inCharge && it.followsEnd(live = true) })
    }

    @Test
    fun `an ease owns the list and hides the jump button`() {
        val policy = policy(JumpedToBottom, Easing(active = true))
        assertFalse(policy.followsRail(1) || policy.followsEnd(live = true) || policy.allowsJumpButton)
        assertTrue(policy.owned(live = false, activeRails = 0))
    }

    @Test
    fun `a restore cancelled by a drag stops owning the list`() {
        val policy = policy(RestorePending(pending = true), up, RestorePending(pending = false))
        assertFalse(policy.owned(live = false, activeRails = 0))
    }

    @Test
    fun `a new message is placed at the end at rest and on opening, and left to the follow mid-stream`() {
        assertTrue(policy().followsAppend(opening = false, live = false))
        assertTrue(policy().followsAppend(opening = true, live = true))
        assertFalse(policy().followsAppend(opening = false, live = true))
        assertFalse(policy(up).followsAppend(opening = false, live = false))
    }

    @Test
    fun `a restore applies the saved follow state`() {
        val policy = policy(RestorePending(pending = true), Restored(isFollowing = false))
        assertFalse(policy.inCharge || policy.restorePending)
    }
}
