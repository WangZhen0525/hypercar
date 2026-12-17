package io.github.hypercar.session

import org.junit.Assert.*
import org.junit.Test

class F52FrameMeterTest {
    private val meter = F52FrameMeter()
    private fun point(t: Long, sent: Long, input: Long = sent, gen: Long = 1, rebuild: Long = 0) =
        meter.add(F52FrameMeter.Point(gen, rebuild, t, input, sent))

    @Test fun realTimeAndSustainedRates() {
        assertNull(point(0, 0))
        assertNull(point(100, 4))
        for (i in 1L..10) {
            val rate = point(i * 1000, i * 60, i * 61)!!
            assertEquals(61.0, rate.source, 0.001)
            if (i < 10) assertNull(rate.average)
        }
        val stalled = point(11000, 600, 660)!!
        assertEquals(0.0, stalled.sent, 0.001)
        assertEquals(60.0, stalled.best!!, 0.001)
        assertEquals(54.0, stalled.average!!, 0.001)
        assertEquals(600.0 / 11, stalled.total, 0.001)
    }

    @Test fun resetOnRebuildGapCounterOrGeneration() {
        point(0, 0)
        assertEquals(50.0, point(1200, 60)!!.sent, 0.001)
        assertNull(point(2200, 15))
        assertNull(point(3200, 20, gen = 2))
        assertNull(point(4200, 90, gen = 2, rebuild = 1))
        assertNull(point(9800, 150, gen = 2, rebuild = 1))
    }

    @Test fun reportAllowsCallAndFramesWithoutNavigation() {
        val report = F52NavigationReport.select(listOf(
            "19:30:00.000  CORE 引擎配置：{\"f52_native_hfp\":true,\"f52_full_nav\":false}",
            "19:30:00.101  F52-LINK: wifi=true dbm=-67 mhz=5180 profile_reported=connected sco=false peer=secret",
            "19:30:00.102  HFP-TIMELINE: event=call_state state=OFFHOOK number=123456",
            "19:30:00.103  F52-FPS: source=58.3 sent=56.6 avg10=56.3 best10=57.1 durationMs=10200",
            "19:30:00.104  UI-COMMAND: type=requestUI params={url:scheme:mobilephone}"
        )).joinToString()
        for (key in listOf("f52_native_hfp=true","f52_full_nav=false","wifi=true","dbm=-67","profile_reported=connected",
            "sco=false","state=OFFHOOK","sent=56.6","avg10=56.3","best10=57.1","UI phone")) assertTrue(key, key in report)
        assertFalse("secret" in report || "123456" in report)
    }
}
