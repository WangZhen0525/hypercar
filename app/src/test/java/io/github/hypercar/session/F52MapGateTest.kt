package io.github.hypercar.session

import org.junit.Assert.*
import org.junit.Test
import io.github.hypercar.core.PipelineDiagnostics

class F52MapGateTest {
    @Test fun onlyMapsOnCurrentSessionWithNoRestrictions() {
        val gate = F52MapGate()
        val maps = """{"url":"maps:"}"""
        assertFalse(gate.accept(0, "requestUI", maps, false, 0))
        assertFalse(gate.accept(1, "changeUIContext", maps, false, 1))
        assertFalse(gate.accept(1, "requestUI", maps, true, 2))
        for (other in listOf("{}", "bad", """{"url":"maps:other"}""", """{"url":"mobilephone:"}""")) {
            assertFalse(gate.accept(1, "requestUI", other, false, 3))
        }
        assertTrue(gate.accept(1, "requestUI", maps, false, 100))
        assertFalse(gate.accept(1, "requestUI", maps, false, 1534))
        assertTrue(gate.accept(1, "requestUI", maps, false, 1600))
        assertTrue(gate.accept(2, "requestUI", maps, false, 1700))
    }

    @Test fun diagnosticsKeepRequestAndReceiverLimitSeparate() {
        val pipe = requireNotNull(PipelineDiagnostics.parse(
            """{"generation":1,"video_requested_fps":30,"display_max_fps":60,"screen_owned":false}"""))
        assertEquals(30, pipe.requestedFps)
        assertEquals(60, pipe.displayMaxFps)
        assertEquals(false, pipe.screenOwned)
    }

    @Test fun reportDoesNotExportPayloads() {
        val result = F52NavigationReport.select(listOf(
            "18:47:02.100  F52-SCREEN: owner_phone=false written=101",
            "18:47:10.100  F52-SCREEN: owner_phone=true requested=30",
            "18:55:13.535  F52-MAP: tx=0x1801f url=private",
            "18:55:14.970  F52-FEEDBACK: retry_ms=5000",
            "18:55:16.000  F52-REFRESH: accepted=true"
        ))
        assertEquals(5, result.size)
        assertTrue("tx=0x1801f" in result[2])
        assertFalse(result.any { "private" in it })
    }
}
