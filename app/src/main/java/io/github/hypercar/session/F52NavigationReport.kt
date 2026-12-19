package io.github.hypercar.session

internal val f52Build = io.github.hypercar.BuildConfig.APPLICATION_ID.endsWith(".f52")

/** Never include raw config, addresses, media titles, map text or audio samples. */
internal object F52NavigationReport {
    private val prefix = Regex("""^(\d\d:\d\d:\d\d\.\d{3})\s+([A-Z0-9-]+): (.*)$""")
    private val fields = Regex("""\b([A-Za-z_][A-Za-z_0-9]*)=(Some\(\d+\)|0x[0-9a-fA-F]+|[0-9.-]+|true|false|phone|receiver|unknown|independent_path|waiting_for_audio_path|after_setup|retained_prompt|silence_timeout|start|no_control_port|firstNonSilentPCM|stop|init|connected|connecting|disconnecting|disconnected|not_connected_reported|OFFHOOK|IDLE|RINGING|ACTIVE|call_state|profile_snapshot|hfp_profile|sco_audio|disable_bluetooth_written|phone_state_access|acl|AudioOnly|Standard|Full)(?=\s|;|$)""")
    private val keys = setOf("tx","retry_ms","full","written","accepted","previous","hfp","a2dp","action","screen_exit","policy","independent","dropped_frames","oldest_ms",
        "queued_frames","oldest_queue_ms","max_dequeued_age_ms","mono_ms","revision","naviMode","modeType","event","permission","profile_reported","sco","skip_disable","wifi","mhz","dbm",
        "source","sent","elapsedMs","avg10","best10","total","durationMs","requested","receiverDuck","monoNs","mono_ns","navStream","navEpoch","prompt",
        "nonzeroInput","localPackets","type","audioFormat","audioLatencyMs","rtsp_status","setup_started",
        "receiver_audio","duck","acknowledged","gain_owner","owner_phone","gain","phase","cseq","active",
        "route","declaration","packets","queuedFrames","skippedSourceFrames","state","peerControlPort",
        "reason","windowPeak","windowNonzero","rate","channels","inputPeak","afterGainPeak")
    private val config = Regex(""""(f52_audio_only|f52_native_hfp|f52_full_nav|f52_receiver_duck|independent_navigation_audio|audio_codec|head_unit_profile)"\s*:\s*"?(true|false|pcm|aac|auto|bmw_id85|bmw_id6|bmw_id9)"?(?=[,}])""")

    fun select(lines: List<String>): List<String> {
        val start = lines.indexOfLast { "引擎配置：" in it }.coerceAtLeast(0)
        val result = mutableListOf<String>()
        var queue = F52QueueStats()
        for (i in start until lines.size) {
            val line = lines[i]
            if ("引擎配置：" in line) {
                result.add("CONFIG " + config.findAll(line).joinToString(" ") { it.groupValues[1] + "=" + it.groupValues[2] })
                continue
            }
            val (time, tag, body) = prefix.matchEntire(line)?.destructured ?: continue
            val detail = when (tag) {
                "F52-MAP", "F52-SCREEN", "F52-FEEDBACK", "F52-REFRESH",
                "F52-DECL", "F52-BEFORE", "F52-ROUTE", "F52-MARK", "CARWITH-NAV", "MAP-NAV-EVENT" -> ""
                "VIDEO-QUEUE" -> {
                    queue = queue.observe("$tag: $body")
                    when {
                        body.startsWith("recovery ") -> "recovery"
                        body.startsWith("recovered ") -> {
                            result.add("$time VIDEO-QUEUE recovered")
                            continue
                        }
                        body.startsWith("gen=") -> "sample"
                        else -> continue
                    }
                }
                "SCREEN-LIFECYCLE", "MODES" -> {
                    val screen = Regex("""\bscreen=([0-2]/[0-2])\b""").find(body)?.groupValues?.get(1) ?: continue
                    result.add("$time SCREEN screen=$screen")
                    continue
                }
                "RECEIVER-UI" -> {
                    if (body.startsWith("screenOwned ")) {
                        val owned = Regex(""""owned"\s*:\s*(true|false)""").find(body)?.groupValues?.get(1) ?: continue
                        result.add("$time SCREEN owned=$owned")
                    }
                    continue
                }
                "HFP-TIMELINE", "F52-HFP", "F52-FPS", "F52-LINK" -> ""
                "UI-COMMAND" -> {
                    if (body.startsWith("type=requestUI ")) result.add("$time UI " +
                        if ("scheme:mobilephone" in body) "phone" else "request")
                    continue
                }
                "F52-NAV","NAV-SETUP","NAV-VOLUME","NAV-MEDIA-LEVEL","NAVIGATION-RESOURCE" -> ""
                "CARWITH-CHANNEL" -> if (body.startsWith("TTS ")) "TTS" else continue
                "AUDIO-D4" -> if ("type=101 " in body) "AltAudio" else continue
                "AUX-AUDIO" -> if ("Navigation" in body || "BMW AltAudio" in body) "Navigation" else continue
                "AUDIO" -> if (body.startsWith("SETUP Pcm ")) "PCM" else continue
                else -> continue
            }
            val status = when {
                "failed" in body -> " failed"
                "timed out" in body -> " timeout"
                " acknowledged" in body -> " acknowledged"
                else -> ""
            }
            val values = fields.findAll(body).filter { it.groupValues[1] in keys }.joinToString(" ") { it.value }
            if (values.isNotEmpty() || status.isNotEmpty() || detail.isNotEmpty()) result.add("$time $tag $detail$status $values")
        }
        if (queue.measured) result.add("F52-QUEUE peakQueued=${queue.peakQueued} peakAgeMs=${queue.peakAgeMs} recoveries=${queue.recoveries} discarded=${queue.discarded}")
        return if (queue.measured || result.any { " F52-" in it || " HFP-TIMELINE " in it || " NAV-" in it || " TTS " in it || " F52-NAV " in it }) result else emptyList()
    }
}
