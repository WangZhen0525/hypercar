package io.github.hypercar.session

import java.util.Locale

/** Sender measurements only. Use elapsed time and cumulative counters including zero-output windows. */
internal class F52FrameMeter {
    data class Point(val generation: Long, val rebuilds: Long, val ms: Long, val input: Long, val sent: Long)
    data class Rate(val source: Double, val sent: Double, val elapsed: Long, val average: Double?,
                    val best: Double?, val total: Double, val duration: Long) {
        fun logLine() = String.format(Locale.ROOT,
            "F52-FPS: source=%.2f sent=%.2f elapsedMs=%d avg10=%.2f best10=%.2f total=%.2f durationMs=%d",
            source, sent, elapsed, average ?: -1.0, best ?: -1.0, total, duration)
    }
    private val samples = ArrayDeque<Point>()
    private var first: Point? = null
    private var best: Double? = null

    fun clear() {
        first = null
        best = null
        samples.clear()
    }

    fun add(p: Point): Rate? {
        val prev = samples.lastOrNull()
        if (prev == null || p.generation != prev.generation || p.rebuilds != prev.rebuilds ||
            p.ms < prev.ms || p.ms - prev.ms > 3500 || p.input < prev.input || p.sent < prev.sent) {
            clear()
            first = p
            samples.addLast(p)
            return null
        }
        val dt = p.ms - prev.ms
        if (dt < 850) return null
        samples.addLast(p)
        while (samples.size > 1 && p.ms - samples[1].ms >= 10_000) samples.removeFirst()
        val start = samples.first()
        val span = p.ms - start.ms
        val avg = if (span >= 10_000) (p.sent - start.sent) * 1000.0 / span else null
        if (avg != null) best = maxOf(best ?: 0.0, avg)
        val base = checkNotNull(first)
        return Rate((p.input - prev.input) * 1000.0 / dt, (p.sent - prev.sent) * 1000.0 / dt,
            dt, avg, best, (p.sent - base.sent) * 1000.0 / (p.ms - base.ms), p.ms - base.ms)
    }
}
