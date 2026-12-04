package com.tamimarafat.ferngeist.acp.bridge.session

import com.agentclientprotocol.model.ContentBlock
import com.tamimarafat.ferngeist.core.model.AssistantSegment
import com.tamimarafat.ferngeist.core.model.ChatMessage
import com.tamimarafat.ferngeist.core.model.CompactionDisplay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CompactionReducerTest {
    private fun reduce(
        messages: List<ChatMessage>,
        vararg events: AppSessionEvent,
    ): List<ChatMessage> =
        events.fold(messages) { current, event ->
            SessionMessageReducer.handleEvent(current, emptyMap(), event).messages
        }

    private val prompt =
        ChatMessage(id = "u1", role = ChatMessage.Role.USER, contentBlocks = listOf(ContentBlock.Text("/compact")))

    private fun List<ChatMessage>.compactions() = flatMap { it.segments }.mapNotNull { it.compaction }

    @Test
    fun `a compaction after a prompt opens a closed reply holding it`() {
        val result = reduce(listOf(prompt), AppSessionEvent.CompactionUpdated("c1", CompactionDisplay.Status.COMPLETED))

        assertEquals(2, result.size)
        val reply = result.last()
        assertEquals(ChatMessage.Role.ASSISTANT, reply.role)
        assertFalse("a compaction is no sign the agent is working", reply.isStreaming)
        assertEquals(AssistantSegment.Kind.COMPACTION, reply.segments.single().kind)
        assertEquals(CompactionDisplay("c1", CompactionDisplay.Status.COMPLETED), reply.segments.single().compaction)
    }

    @Test
    fun `the summary patch lands on the same compaction`() {
        val result =
            reduce(
                listOf(prompt),
                AppSessionEvent.CompactionUpdated("c1", CompactionDisplay.Status.COMPLETED),
                AppSessionEvent.CompactionUpdated(
                    "c1",
                    CompactionDisplay.Status.COMPLETED,
                    summary = TextPatch.Set("## Goal"),
                ),
            )

        assertEquals(
            listOf(CompactionDisplay("c1", CompactionDisplay.Status.COMPLETED, summary = "## Goal")),
            result.compactions(),
        )
    }

    @Test
    fun `chunks start a running compaction and append to its summary`() {
        val result =
            reduce(
                listOf(prompt),
                AppSessionEvent.CompactionUpdated("c1", summary = TextPatch.Append("one ")),
                AppSessionEvent.CompactionUpdated("c1", summary = TextPatch.Append("two")),
            )

        assertEquals(
            listOf(CompactionDisplay("c1", CompactionDisplay.Status.IN_PROGRESS, summary = "one two")),
            result.compactions(),
        )
    }

    @Test
    fun `a compaction mid reply joins that reply and keeps its streaming state`() {
        val reply =
            ChatMessage(
                id = "a1",
                role = ChatMessage.Role.ASSISTANT,
                isStreaming = true,
                segments =
                    kotlinx.collections.immutable.persistentListOf(
                        AssistantSegment(
                            kind = AssistantSegment.Kind.MESSAGE,
                            contentBlock = ContentBlock.Text("working"),
                        ),
                    ),
            )

        val result =
            reduce(listOf(prompt, reply), AppSessionEvent.CompactionUpdated("c1", CompactionDisplay.Status.COMPLETED))

        assertEquals(2, result.size)
        val kinds = result.last().segments.map { it.kind }
        assertEquals(listOf(AssistantSegment.Kind.MESSAGE, AssistantSegment.Kind.COMPACTION), kinds)
        assertEquals(true, result.last().isStreaming)
    }

    @Test
    fun `a later compaction with another id is a second one`() {
        val result =
            reduce(
                listOf(prompt),
                AppSessionEvent.CompactionUpdated("c1", CompactionDisplay.Status.COMPLETED),
                AppSessionEvent.CompactionUpdated("c2", CompactionDisplay.Status.FAILED, error = TextPatch.Set("boom")),
            )

        assertEquals(listOf("c1", "c2"), result.compactions().map { it.compactionId })
        assertEquals("boom", result.compactions().last().error)
    }
}
