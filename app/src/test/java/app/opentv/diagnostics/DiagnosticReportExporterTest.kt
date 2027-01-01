package app.opentv.diagnostics

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class DiagnosticReportExporterTest {
    @Test
    fun reportContainsMeasurementsButNotRawErrorsOrCredentials() {
        val session = StreamSession(
            channelId = 7,
            sourceId = 3,
            groupKey = "news",
            channelName = "News HD",
            host = "media.example.com",
            container = "hls",
            startedAtMillis = 1000,
            watchedMillis = 5000,
            startupMillis = 900,
            stallCount = 2,
            stallMillis = 1200,
            reconnects = 1,
            loadErrors = 1,
            fatalErrors = 0,
            lastError = "https://media.example.com/live?username=secret&password=hidden",
            throughputBps = 4_000_000,
        )
        val probe = ProbeResult(
            kind = ProbeResult.KIND_PORTAL,
            host = "portal.example.com",
            atMillis = 2000,
            ok = false,
            error = "token=private",
            ttfbMillis = 800,
        )

        val report = DiagnosticReportExporter.create(3000, listOf(session), listOf(probe))

        assertThat(report).contains("\"stallCount\": 2")
        assertThat(report).contains("media.example.com")
        assertThat(report).contains("portal.example.com")
        assertThat(report).doesNotContain("secret")
        assertThat(report).doesNotContain("hidden")
        assertThat(report).doesNotContain("token=private")
        assertThat(report).doesNotContain("lastError")
        assertThat(report).doesNotContain("\"error\"")
    }

    @Test
    fun suspiciousHostIsRemoved() {
        val probe = ProbeResult(
            kind = ProbeResult.KIND_STREAM,
            host = "user:password@host.example/path?token=secret",
            atMillis = 1,
            ok = true,
        )

        val report = DiagnosticReportExporter.create(2, emptyList(), listOf(probe))

        assertThat(report).contains("\"host\": \"\"")
        assertThat(report).doesNotContain("password")
        assertThat(report).doesNotContain("secret")
    }
}
