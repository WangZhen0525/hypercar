package io.github.hypercar.session

import org.json.JSONObject

/** Rust already restricts requestUI to the owned main display. Never forward arbitrary URIs. */
internal class F52MapGate {
    private var lastAttempt = 0L
    private var lastMs = 0L

    @Synchronized fun accept(attempt: Long, kind: String, payload: String, blocked: Boolean, nowMs: Long): Boolean {
        if (attempt <= 0 || blocked || kind != "requestUI") return false
        if (runCatching { JSONObject(payload).opt("url") }.getOrNull() != "maps:") return false
        if (lastAttempt == attempt && nowMs - lastMs < 1500L) return false
        lastAttempt = attempt
        lastMs = nowMs
        return true
    }
}
