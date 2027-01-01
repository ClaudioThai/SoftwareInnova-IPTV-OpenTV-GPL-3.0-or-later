/*
 * This file is part of OpenTV.
 * Copyright (C) 2026 The OpenTV Contributors
 * Licensed under the GNU General Public License v3.0 or later.
 */
package app.opentv.diagnostics

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Builds a support report from locally retained measurements.
 *
 * Deliberately excludes provider URLs, playlist URLs, credentials, tokens and raw exception
 * messages. Host values are accepted only when they look like a plain DNS name or IP address.
 */
object DiagnosticReportExporter {
    private val json = Json { prettyPrint = true }

    fun create(
        generatedAtMillis: Long,
        sessions: List<StreamSession>,
        probes: List<ProbeResult>,
    ): String = json.encodeToString(
        buildJsonObject {
            put("schemaVersion", 1)
            put("generatedAtMillis", generatedAtMillis)
            put("privacy", "No playlist URLs, provider URLs, credentials, tokens or raw error messages.")
            put("sessions", buildJsonArray {
                sessions.forEach { row ->
                    add(buildJsonObject {
                        put("startedAtMillis", row.startedAtMillis)
                        put("channelName", row.channelName.take(160))
                        put("host", safeHost(row.host))
                        put("container", row.container.take(16))
                        put("watchedMillis", row.watchedMillis)
                        put("startupMillis", row.startupMillis)
                        put("stallCount", row.stallCount)
                        put("stallMillis", row.stallMillis)
                        put("reconnects", row.reconnects)
                        put("loadErrors", row.loadErrors)
                        put("fatalErrors", row.fatalErrors)
                        put("droppedFrames", row.droppedFrames)
                        put("bitrateBps", row.bitrateBps)
                        put("throughputBps", row.throughputBps)
                        put("width", row.width)
                        put("height", row.height)
                        put("backwardJumps", row.backwardJumps)
                        put("streamGaps", row.streamGaps)
                        put("vpn", row.vpn)
                        put("transport", row.transport.take(16))
                    })
                }
            })
            put("probes", buildJsonArray {
                probes.forEach { row ->
                    add(buildJsonObject {
                        put("kind", row.kind.take(24))
                        put("atMillis", row.atMillis)
                        put("ok", row.ok)
                        put("host", safeHost(row.host))
                        put("httpCode", row.httpCode)
                        put("dnsMillis", row.dnsMillis)
                        put("connectMillis", row.connectMillis)
                        put("tlsMillis", row.tlsMillis)
                        put("ttfbMillis", row.ttfbMillis)
                        put("latencyMillis", row.latencyMillis)
                        put("jitterMillis", row.jitterMillis)
                        put("throughputBps", row.throughputBps)
                        put("bitrateBps", row.bitrateBps)
                        put("bytes", row.bytes)
                        put("vpn", row.vpn)
                        put("transport", row.transport.take(16))
                    })
                }
            })
        },
    )

    private fun safeHost(value: String): String {
        val host = value.trim().lowercase().removePrefix("[").removeSuffix("]")
        if (host.length !in 1..253) return ""
        return if (host.matches(Regex("[a-z0-9.-]+")) && !host.startsWith(".") &&
            !host.endsWith(".") && ".." !in host && host.none { it == '/' || it == '@' }
        ) host else ""
    }
}
