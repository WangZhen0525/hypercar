package io.github.hypercar.session

import org.junit.Assert.*
import org.junit.Test

class F52NavigationReportTest {
    @Test fun reportsActualNavigationWriteAndPhoneTransitionWithoutIdentity() {
        val lines = listOf(
            "12:00:00.000  F52-BEFORE: hfp=true a2dp=unknown mac=secret",
            "12:00:01.000  HFP-TIMELINE: event=acl state=connected",
            "12:00:02.000  HFP-TIMELINE: event=hfp_profile previous=connecting state=disconnected",
            "12:00:03.000  F52-DECL: active=true full=true written=true rtsp_status=200 accepted=true"
        )
        val text = F52NavigationReport.select(lines).joinToString()
        for (field in listOf("hfp=true", "a2dp=unknown", "event=acl", "previous=connecting", "full=true",
            "written=true", "rtsp_status=200", "accepted=true")) assertTrue(field, field in text)
        assertFalse("secret" in text)
    }

    @Test fun latestConnectionOnlyAndNoPersonalFields() {
        val lines = listOf(
            "20:00:00.000  NAV-VOLUME: navStream=555",
            """21:00:00.000  CORE 引擎配置：{"device_name":"secret","audio_codec":"pcm","independent_navigation_audio":true,"f52_receiver_duck":true}""",
            "21:00:01.001  CARWITH-CHANNEL: TTS reason=firstNonSilentPCM windowPeak=1777 address=secret",
            "21:00:01.010  NAV-SETUP: navStream=321 rtsp_status=Some(200) audioFormat=0x40000000",
            "21:00:01.020  NAV-VOLUME: phase=after_setup duck=true acknowledged=true",
            "21:00:01.030  F52-NAV: navStream=321 nonzeroInput=true localPackets=1 receiverDuck=true",
            "21:00:01.040  CARWITH-NAV: road=secret",
            "21:00:01.050  NAV-VOLUME: phase=retained_prompt duck=false acknowledged=true"
        )
        val report = F52NavigationReport.select(lines).joinToString()
        for (key in listOf("audio_codec=pcm","f52_receiver_duck=true","windowPeak=1777","rtsp_status=Some(200)",
            "audioFormat=0x40000000","duck=true","duck=false","nonzeroInput=true","receiverDuck=true","localPackets=1"))
            assertTrue(key, key in report)
        assertFalse("secret" in report || "555" in report)
    }

    @Test fun rejectUnrelatedAndPreserveTimeout() {
        assertTrue(F52NavigationReport.select(listOf("20:00:00.000  AUDIO: SETUP Pcm 48000Hz")).isEmpty())
        val report = F52NavigationReport.select(listOf("20:00:00.000  NAV-VOLUME: phase=after_setup duck ACK timed out after write"))
        assertTrue("timeout" in report.single())
    }
}
