package io.github.hypercar.session

/** Counts only frames explicitly discarded by queue recovery, never network or receiver losses. */
internal data class F52QueueStats(
    val mode: String = "",
    val peakAgeMs: Long = 0,
    val peakQueued: Long = 0,
    val recoveries: Long = 0,
    val discarded: Long = 0,
    val measured: Boolean = false,
) {
    fun observe(line: String): F52QueueStats {
        if (line.startsWith("F52-ROUTE: ")) {
            val mode = when (line.substringAfter("policy=").substringBefore(' ')) {
                "Full" -> "完整声明"
                "Standard" -> "标准"
                "AudioOnly" -> "仅导航音频"
                else -> return this
            }
            return copy(mode = mode)
        }
        val recovery = line.startsWith("VIDEO-QUEUE: recovery ")
        if (!recovery && !line.startsWith("VIDEO-QUEUE: gen=")) return this
        val fields = numeric.findAll(line).associate { it.groupValues[1] to it.groupValues[2].toLongOrNull() }
        val dropped = if (recovery) fields["dropped_frames"] ?: return this else 0L
        val queued = if (recovery) 0L else fields["queued_frames"] ?: return this
        return copy(
            peakAgeMs = maxOf(peakAgeMs, fields["oldest_queue_ms"] ?: 0L,
                fields["max_dequeued_age_ms"] ?: 0L, fields["oldest_ms"] ?: 0L),
            peakQueued = maxOf(peakQueued, queued),
            recoveries = recoveries + if (recovery) 1L else 0L,
            discarded = discarded + dropped,
            measured = true,
        )
    }
    companion object {
        private val numeric = Regex("""\b(queued_frames|oldest_queue_ms|max_dequeued_age_ms|oldest_ms|dropped_frames)=(\d{1,12})(?=[;\s]|$)""")
    }
}
