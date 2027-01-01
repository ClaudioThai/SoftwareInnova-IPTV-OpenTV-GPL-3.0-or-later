# SoftwareInnova IPTV — Network Diagnostics Beta readiness

## Scope

This branch is a separate Beta line. It must never be merged into `main` until Claudio has installed and approved the APK. The stable app remains unchanged.

## Source audit (before new implementation)

The upstream-derived source already contains a substantial diagnostics subsystem:

- `diagnostics/NetworkProbe.kt`: measures the general Internet baseline, provider portal response and individual stream delivery. It records transport and VPN state, DNS/connect/TLS/TTFB timings, latency, jitter and throughput where measurable.
- `diagnostics/StreamHealthRecorder.kt`: observes actual playback and records startup time, stalls and stall duration, reconnects, dropped frames, stream gaps, bitrate and buffer/delivery information. It deliberately stores host names rather than full stream URLs so provider credentials are not written to the diagnostic session.
- `diagnostics/DiagnosticsRepository.kt`: persists probes and playback sessions, derives provider/channel health and runs the guided “Fix my streams” sequence.
- `diagnostics/StreamScoring.kt`: scores playback history and ranks alternate copies.
- `diagnostics/StreamOptimizer.kt`: tests copies sequentially and can use the results to choose a better copy.
- `ui/settings/DiagnosticsScreen.kt`: exposes the speed test, provider tests, copy tests, VPN comparison, findings, playback trouble records and optimisation entry.
- `ui/settings/OptimiseScreen.kt`: exposes the optimisation scope, progress, outcome and settings.

These are existing OpenTV features. Merely changing the version name or application ID does not make them new SoftwareInnova functionality.

## Gaps to close before calling this a SoftwareInnova Network Diagnostics Beta

1. Give diagnostics a clearly identifiable entry point and product description, while retaining the IPTV player.
2. Add a user-controlled export of a diagnostic report (JSON first; a human-readable summary can follow). Export must never include full playlist URLs, usernames, passwords, access tokens or raw provider credentials.
3. Make the report explain whether a fault appears to be on the local connection, provider portal/stream, or device decoder, and clearly mark insufficient measurements instead of guessing.
4. Verify the diagnostics history and retention/clear behaviour, including what is stored locally and what is never transmitted.
5. Verify Android TV remote navigation and phone/tablet layouts.
6. Add focused unit tests for report redaction, report contents and diagnosis thresholds.
7. Run all four existing Gradle test variants and build the Beta APK only after the above checks pass.

## Acceptance checks

- Internet test returns speed, latency and jitter, or a clear failure reason.
- Provider test identifies the tested provider without exposing credentials.
- Stream test measures a selected channel and does not interrupt an active playback/recording.
- Playback history reports stalls, startup, reconnects and decoder/device symptoms.
- VPN comparison is labelled as a comparison, not a guarantee that a VPN improves IPTV.
- Optimisation does not run concurrently with playback or recording.
- Exported report contains no playlist URL or credential material.
- Beta has a distinct application ID and can coexist with stable.
- CI test reports are reviewed; successful compilation alone is not acceptance.

## Current status

The diagnostics engine and UI described above exist in the source. The separate Beta branch/build configuration exists. The additional SoftwareInnova product work and the acceptance checks above are not yet complete. No APK should be presented as a completed Network Diagnostics Beta until they are.
