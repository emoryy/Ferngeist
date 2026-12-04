package com.tamimarafat.ferngeist.acp.bridge.connection

/** What an [AcpTransportClient] reports back to the [AcpConnection] that owns it. */
internal interface AcpTransportListener {
    fun updateConnectionState(state: AcpConnectionState)

    suspend fun emitManagerEvent(event: AcpManagerEvent)

    /** Runs after a background reconnect's handshake, before Connected is announced. */
    suspend fun onReconnected(result: AcpInitializeResult) {}

    /** [quiet]: the turn was typed in the agent's terminal, so its end is no outcome to report. */
    suspend fun onRemoteTurnEnded(
        sessionId: String,
        stopReason: String,
        durationMs: Long?,
        quiet: Boolean,
    ) {}

    /** Runs when the gateway reports it restored a session itself; see [RemoteResumed]. */
    suspend fun onRemoteResumed(
        sessionId: String,
        replayedFrames: Int,
    ) {}
}
