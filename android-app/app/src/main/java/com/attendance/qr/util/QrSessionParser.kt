package com.attendance.qr.util

import android.net.Uri
import org.json.JSONObject
import java.net.URLDecoder

object QrSessionParser {
    fun extractSessionId(raw: String): String? {
        val data = raw.trim()
        if (data.isEmpty()) return null

        runCatching {
            val uri = Uri.parse(data)
            val payload = uri.getQueryParameter("data")
            if (!payload.isNullOrBlank()) {
                val json = JSONObject(payload)
                return json.optString("sessionId")
                    .ifBlank { json.optString("session_id") }
                    .ifBlank { null }
            }
        }

        runCatching {
            val json = JSONObject(data)
            return json.optString("sessionId")
                .ifBlank { json.optString("session_id") }
                .ifBlank { null }
        }

        if (data.contains("sessionId=")) {
            val query = data.substringAfter("?")
            return query.split("&")
                .mapNotNull { part ->
                    val pieces = part.split("=", limit = 2)
                    if (pieces.size == 2 && pieces[0] == "sessionId") {
                        runCatching { URLDecoder.decode(pieces[1], Charsets.UTF_8.name()) }.getOrDefault(pieces[1])
                    } else null
                }
                .firstOrNull()
                ?.ifBlank { null }
        }

        return null
    }
}
