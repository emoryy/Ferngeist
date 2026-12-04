package com.tamimarafat.ferngeist.acp.bridge.connection.catchup

import com.tamimarafat.ferngeist.acp.bridge.connection.ScriptedTransport
import com.tamimarafat.ferngeist.acp.bridge.connection.SessionAttachRpc
import com.tamimarafat.ferngeist.acp.bridge.connection.clientOver
import com.tamimarafat.ferngeist.acp.bridge.connection.installSdkClient
import com.tamimarafat.ferngeist.acp.bridge.connection.newGateway
import com.tamimarafat.ferngeist.acp.bridge.session.SessionBridge
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A turn typed in the agent's terminal while the phone follows the session: no prompt of the phone
 * started it, so only a turn-ended notice ends it, and the agent marks its own as a terminal turn.
 */
class TerminalTurnEndTest {
    private val deskReply =
        """{"jsonrpc":"2.0","method":"session/update","params":{"sessionId":"s1","update":""" +
            """{"sessionUpdate":"agent_message_chunk","content":{"type":"text","text":"done"}}}}"""

    private fun turnEnded(extra: String) =
        """{"jsonrpc":"2.0","method":"_ferngeist/turn_ended","params":{"sessionId":"s1","stopReason":"end_turn"$extra}}"""

    /** Follows a desk turn until [notice] ends it; the SDK delivers on its own thread, so each step is awaited. */
    private suspend fun followDeskTurn(notice: String): SessionBridge {
        val transport = ScriptedTransport(mapOf("session/load" to listOf(LOADED)))
        val gateway = newGateway()
        val client = clientOver(transport)
        client.protocol.onRemoteTurnEnded(gateway::endRemoteTurn)
        installSdkClient(gateway, client.also { it.protocol.start() })
        val bridge = gateway.attachSession(SessionAttachRpc.LOAD, "s1", "/w") as SessionBridge
        transport.receive(deskReply)
        bridge.snapshot.first { it.isStreaming }
        transport.receive(notice)
        bridge.snapshot.first { !it.isStreaming }
        return bridge
    }

    @Test
    fun `a terminal turn's end stops the reply without a completion to report`() =
        runTest {
            val bridge = followDeskTurn(turnEnded(""","_meta":{"ferngeist/turnOrigin":"terminal"}"""))

            assertEquals(0L, bridge.snapshot.value.turnCompletionSequence)
        }

    @Test
    fun `the gateway's notice for a phone prompt still counts as a completion`() =
        runTest {
            val bridge = followDeskTurn(turnEnded(""))

            assertTrue(bridge.snapshot.value.turnCompletionSequence > 0)
        }

    private companion object {
        const val LOADED = """{"jsonrpc":"2.0","id":${'$'}ID,"result":{}}"""
    }
}
