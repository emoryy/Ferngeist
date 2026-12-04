package com.tamimarafat.ferngeist.acp.bridge.connection

import com.agentclientprotocol.annotations.UnstableApi
import com.agentclientprotocol.model.SessionUpdate
import com.tamimarafat.ferngeist.acp.bridge.session.AppSessionEvent
import com.tamimarafat.ferngeist.acp.bridge.session.TextPatch
import com.tamimarafat.ferngeist.core.model.CompactionDisplay
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/*
 * Context compaction updates. The ACP SDK's v1 model has no type for them yet, so they arrive as
 * an [SessionUpdate.UnknownSessionUpdate] whose raw JSON is read here. An agent sends them only to
 * a client that announced [COMPACTION_CAPABILITY_META_KEY].
 */

/**
 * `_meta` key in the client capabilities that announces compaction support. The SDK's v1
 * `ClientCapabilities` has no `session.compaction` field to say it the standard way.
 */
internal const val COMPACTION_CAPABILITY_META_KEY = "ferngeist/compaction"

private const val COMPACTION_UPDATE = "compaction_update"
private const val COMPACTION_SUMMARY_CHUNK = "compaction_summary_chunk"

/** An update the SDK does not model: a compaction when it is one, otherwise [AppSessionEvent.Unknown]. */
@OptIn(UnstableApi::class)
internal fun SessionUpdate.UnknownSessionUpdate.toEvent(): AppSessionEvent =
    compactionEvent() ?: AppSessionEvent.Unknown(toString())

/** The compaction event an unknown update carries, or null when it is something else or malformed. */
@OptIn(UnstableApi::class)
private fun SessionUpdate.UnknownSessionUpdate.compactionEvent(): AppSessionEvent.CompactionUpdated? {
    val json = rawJson
    val id = json.string("compactionId")?.takeIf { it.isNotBlank() } ?: return null
    return when (sessionUpdateType) {
        COMPACTION_UPDATE ->
            AppSessionEvent.CompactionUpdated(
                compactionId = id,
                status = compactionStatus(json.string("status")),
                summary = json.textPatch("summary") { it.contentText() },
                error = json.textPatch("error") { it.jsonPrimitive.contentOrNull },
            )
        COMPACTION_SUMMARY_CHUNK -> {
            val text = (json["content"] as? JsonObject)?.blockText() ?: return null
            AppSessionEvent.CompactionUpdated(compactionId = id, summary = TextPatch.Append(text))
        }
        else -> null
    }
}

private fun JsonObject.string(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull

/** Unknown status strings are allowed by the protocol; they leave the status unchanged. */
private fun compactionStatus(value: String?): CompactionDisplay.Status? =
    when (value) {
        "in_progress" -> CompactionDisplay.Status.IN_PROGRESS
        "completed" -> CompactionDisplay.Status.COMPLETED
        "failed" -> CompactionDisplay.Status.FAILED
        "cancelled" -> CompactionDisplay.Status.CANCELLED
        else -> null
    }

/** Omitted keeps the stored value, null clears it, anything else replaces it. */
private fun JsonObject.textPatch(
    key: String,
    read: (JsonElement) -> String?,
): TextPatch {
    val value = this[key] ?: return TextPatch.Keep
    if (value is JsonNull) return TextPatch.Set(null)
    return TextPatch.Set(runCatching { read(value) }.getOrNull())
}

/** The text blocks of a content array, joined; an empty array clears the summary. */
private fun JsonElement.contentText(): String? =
    (this as? JsonArray)
        ?.mapNotNull { (it as? JsonObject)?.blockText() }
        ?.joinToString("\n\n")
        ?.takeIf { it.isNotEmpty() }

private fun JsonObject.blockText(): String? = if (string("type") == "text") string("text") else null
