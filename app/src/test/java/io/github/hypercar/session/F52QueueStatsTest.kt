package io.github.hypercar.session

import org.junit.Assert.*
import org.junit.Test

class F52QueueStatsTest {
    @Test fun zeroQueueAndResyncDoNotCountAsDiscard() {
        val s = F52QueueStats().observe("F52-ROUTE: policy=AudioOnly independent=true")
            .observe("VIDEO-QUEUE: gen=6 queued_frames=0 oldest_queue_ms=na max_dequeued_age_ms=294")
            .observe("VIDEO-QUEUE: recovery dropped_frames=na")
            .observe("VIDEO-QUEUE: recovered conn=Some(9)")
        assertEquals("仅导航音频", s.mode)
        assertTrue(s.measured)
        assertEquals(0L, s.discarded)
        assertEquals(294L, s.peakAgeMs)
        assertEquals(0L, s.recoveries)
    }

    @Test fun screenAndQueueTimelineExcludesPrivateDataAndOlderRuns() {
        val report = F52NavigationReport.select(listOf(
            "19:29:00.101  VIDEO-QUEUE: recovery dropped_frames=99 oldest_ms=555",
            "19:30:00.000  CORE 引擎配置：{\"f52_audio_only\":true,\"f52_full_nav\":false}",
            "19:30:00.111  F52-ROUTE: policy=AudioOnly independent=true",
            "19:30:02.125  RECEIVER-UI: screenOwned {\"owned\":true}",
            "19:31:19.884  CARWITH-NAV: decoded action=1 road=secret",
            "19:31:20.820  VIDEO-QUEUE: gen=6 connId=7654321 queued_frames=16 oldest_queue_ms=242 max_dequeued_age_ms=221",
            "19:31:24.340  SCREEN-LIFECYCLE: reconcile screen=1/1 revision=0",
            "19:31:36.045  VIDEO-QUEUE: recovery conn=Some(9) dropped_frames=18 dropped_bytes=1623255 oldest_ms=303; waiting for live sync",
            "19:31:36.321  F52-MARK: screen_exit=true mono_ns=123456",
            "19:31:37.053  VIDEO-QUEUE: recovered conn=Some(9) first_frame_pts_us=98432",
            "19:31:37.915  UI-COMMAND: type=requestUI params={url:string(0B)}"
        )).joinToString("\n")
        for (key in listOf("f52_audio_only=true", "policy=AudioOnly", "owned=true", "screen=1/1", "action=1",
            "screen_exit=true", "UI request", "peakQueued=16 peakAgeMs=303 recoveries=1 discarded=18"))
            assertTrue(key, key in report)
        assertFalse("secret" in report || "7654321" in report || "555" in report)
    }
}
