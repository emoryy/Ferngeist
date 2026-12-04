@file:OptIn(com.agentclientprotocol.annotations.UnstableApi::class)

package com.tamimarafat.ferngeist.acp.bridge.connection

import com.agentclientprotocol.model.SessionUpdate
import com.agentclientprotocol.rpc.ACPJson
import com.tamimarafat.ferngeist.acp.bridge.session.AppSessionEvent
import com.tamimarafat.ferngeist.acp.bridge.session.TextPatch
import com.tamimarafat.ferngeist.core.model.CompactionDisplay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Compaction updates come through the SDK as unknown updates; the raw JSON is all there is. */
class CompactionUpdatesTest {
    private fun map(json: String): AppSessionEvent? =
        AcpSessionUpdateMapper.mapSessionUpdateToEvent(ACPJson.decodeFromString(SessionUpdate.serializer(), json))

    @Test
    fun `an update with a summary sets status and summary text`() {
        val event =
            map(
                """{"sessionUpdate":"compaction_update","compactionId":"c1","status":"completed",
                   "summary":[{"type":"text","text":"## Goal"},{"type":"text","text":"- fix it"}]}""",
            )

        assertEquals(
            AppSessionEvent.CompactionUpdated(
                compactionId = "c1",
                status = CompactionDisplay.Status.COMPLETED,
                summary = TextPatch.Set("## Goal\n\n- fix it"),
            ),
            event,
        )
    }

    @Test
    fun `omitted fields keep, null clears, an empty summary clears`() {
        val omitted = map("""{"sessionUpdate":"compaction_update","compactionId":"c1","status":"in_progress"}""")
        val nulled =
            map(
                """{"sessionUpdate":"compaction_update","compactionId":"c1","status":"failed",""" +
                    """"summary":null,"error":"boom"}""",
            )
        val empty =
            map("""{"sessionUpdate":"compaction_update","compactionId":"c1","status":"completed","summary":[]}""")

        assertEquals(AppSessionEvent.CompactionUpdated("c1", CompactionDisplay.Status.IN_PROGRESS), omitted)
        assertEquals(
            AppSessionEvent.CompactionUpdated(
                "c1",
                CompactionDisplay.Status.FAILED,
                TextPatch.Set(null),
                TextPatch.Set("boom"),
            ),
            nulled,
        )
        assertEquals(TextPatch.Set(null), (empty as AppSessionEvent.CompactionUpdated).summary)
    }

    @Test
    fun `a summary chunk appends and leaves the status alone`() {
        val event =
            map(
                """{"sessionUpdate":"compaction_summary_chunk","compactionId":"c1",""" +
                    """"content":{"type":"text","text":"more"}}""",
            )

        assertEquals(AppSessionEvent.CompactionUpdated("c1", status = null, summary = TextPatch.Append("more")), event)
    }

    @Test
    fun `an unknown status leaves the status unchanged`() {
        val event = map("""{"sessionUpdate":"compaction_update","compactionId":"c1","status":"paused"}""")

        assertEquals(null, (event as AppSessionEvent.CompactionUpdated).status)
    }

    @Test
    fun `other unknown updates and compactions without an id stay unknown`() {
        assertTrue(map("""{"sessionUpdate":"notice","message":"hi"}""") is AppSessionEvent.Unknown)
        assertTrue(map("""{"sessionUpdate":"compaction_update","status":"completed"}""") is AppSessionEvent.Unknown)
    }
}
