# UI and bounded reconnection — 2026-10-01

## Artifact and scope

- Final installed `realDebug`: **0.1.9-prototype**, versionCode 10, POCO X7 Pro / Android 16. Installed/local SHA-256: `1240bae3588740d62b2f1bebf63cf40748c95826645318fefd333aa0a0912b38`.
- An earlier 0.1.9 candidate hash was `8d565e8a07b622bb663f168aa7e2927f93ca4a2622eec2c105afd65b18a7273a`; `poco-five-landscape-boost-v019` captures that candidate. Final transport follow-up changes closed-socket classification, not UI source. Tags ending `final-v019` refer to the final hash above; earlier captures are preserved, not relabeled.
- Both debug variants build/lint; realRelease builds and permission dump has no INTERNET. No new SDK/permission/exported service/telemetry or audio persistence was added. Release uses no debug TCP transport.
- Latest JVM XML: real **118 cases / 117 passed / 1 skipped**, demo **117 / 117 passed**, zero failures/errors. Skip reserves debug gateway port 35000 for POCO. Six integration cases per variant use auxiliary 35002/35001.
- Primary ELM327 remains PID 9895 at 127.0.0.1:35000. ADB reverse was verified before USB loss at the final observation; current phone route/session cannot be claimed live. No physical OBDII connection, simulator restart or reverse-removal fault was performed.

## Versioned UI evidence

| Version / evidence | Observed result / limit |
| --- | --- |
| 0.1.6 / `poco-performance-before-v017.png` | Before: BOOST only appeared as text outside RPM. |
| 0.1.7 / `poco-home-landscape-live-v017.png` | Full-width spectrum, player and three real-size square gauges, no scroll. Capture inactive; no new audio test. |
| 0.1.7 / `poco-five-landscape-boost-v017`, `poco-central-landscape-boost-v017`, `poco-five-portrait-boost-v017`, `poco-central-portrait-boost-v017` PNG/XML | Five primary instruments square/contained, no scroll, supplemental BOOST inside MOTOR. Pixel inspection confirms RPM/scale and full BOOST numbers (including negative); simulation retained during switching/rotation. |
| 0.1.7 / `poco-home-portrait-live-v017.png` | **Failed glyph check despite PASS bounds:** last BOOST decimal clipped. Preserved failed attempt, not final acceptance. |
| 0.1.8 / `poco-home-portrait-live-v018.png/.xml` | All three gauges contained/no scroll; pixel inspection confirms full `-0,59`, `14,7`, unsupported oil without fabricated value. Typography/hub correction is also in 0.1.9. |
| 0.1.8 / `poco-health-portrait-v018.png/.xml` | Health navigation/source/coverage and qualified coolant/voltage/unsupported oil visible with Scanner/Settings actions. Coverage explicitly not a health score. Action buttons were not yet flow-tested in this capture. |
| 0.1.8 / `poco-economy-portrait-v018.png/.xml` | Economy shows speed/RPM/fuel/BOOST and simulated origin; explicitly no calculated efficiency/range/consumption. Settings visible. |

0.1.9 phone follow-up is recorded below as executed. Earlier version numbers are not relabeled. Home/Performance interpolation source is preserved; the 0.1.6 silent motion video is historical evidence, not a new frame-rate measurement.

## Final phone follow-up — incomplete after USB loss

- Final hash above installed via `adb install -r`: Success; cold launch status OK, 895 ms. Hash of installed base.apk matched local APK. Preferences/data preserved; no uninstall/permission grant or physical OBD selection.
- Final candidate explicitly connected to debug USB simulator; UI confirmed ELM327 v1.5/simulated banner/version 0.1.9. Navigation to Performance subsequently succeeded. This proves initial connection/launch, not recovery after the later USB loss.
- Guarded automation refused a changed-bound target twice, then stopped when app window focus could not be confirmed. No Enter was sent to an unverified target/overlay. A subsequent device check at **17:00 America/Sao_Paulo** returned zero ADB devices; reverse listing failed with no device. Exact cause of USB loss is unrecorded.
- Same emulator PID 9895/listener, ADB PID 8872 and preview PID 9920 remained; no main-client ESTABLISHED session at final check. No replacement simulator or physical OBDII connection was attempted.
- `poco-central-landscape-final-v019`, `poco-five-landscape-final-v019`, `poco-home-landscape-final-v019` were planned tags but were **not produced**, because the sequence stopped before capture. Do not cite them as evidence. Health/Economy landscape, current Music/Navigation and secondary-action flows also remain open; portrait 0.1.8 and all four Performance 0.1.7 checks remain the actual evidence above.
- User asked to reconnect. Resume by verifying authorized USB, only the existing loopback reverse, explicit simulator connection and serial final PNG/XML checks. Preserve main process; do not interpret silence as needing restart.

## Reconnection implementation and checks

- `ObdConnectionLoop` is used by the process-owned controller for initial connection and polling. Five total attempts per user activation; bounded waits 500/1,000/2,000/4,000 ms, without jitter or budget reset after successful samples.
- Only explicit transient transport category, IOException and operation timeout retry. Permission/Bluetooth/pairing/unsupported/protocol/unknown failures stop. Revalidating disabled/unavailable Bluetooth cancels existing work. User disconnect/session end/service destroy/debug onStop cancel the same lifetime; no automatic restart after process death.
- Client closes before retry; controller clears scanner/qualified telemetry, maintains CONNECTING and preserves simulated origin. A recovered client performs new ELM initialization/discovery/scheduler/sampler. Job identity/activity prevents obsolete jobs changing current state.
- A closed concrete transport now emits EOFException (an IOException) instead of IllegalStateException; otherwise a scanner-closed link could be misclassified as a permanent failure. Cancellation still takes precedence: a test closes via EOF while the polling job is manually cancelled and verifies no retry/terminal event.
- Ten loop tests per variant: initial transport cap/delays; all terminal categories; repeated polling loss without budget reset; successful recovery; permission revocation; hidden unknown errors; cancel during backoff; cancel during polling; late returned client disposal; operation timeout versus parent timeout cancellation.
- One added TCP integration case per variant closes **only its own auxiliary client** after a valid sample, observes one retry/virtual 500 ms wait, reconnects with fresh handshake and gets another qualified BOOST sample. Both sockets close. Does not fault the emulator process or phone tunnel, measure real backoff timing, or exercise RFCOMM.
- A first full rerun exposed a flaky **test**: a 1 ms parent deadline could fire before connection, making an expected close-count invalid. It was replaced with cancellation of an already-polling job using an actual timeout cause. Final suites pass; no failure is silently omitted.

## Remaining acceptance

- Other phone sizes/font scales, reduced motion, screen-reader/touch targets, frame pacing/resources/distraction, long session/background/OEM and real Bluetooth cycles are open.
- Health/Economy engines/approved formulas, full diagnosis and persistence/export remain open. Coverage is not a vehicle diagnosis.
- Navigation confirmation/handoff is implemented, but external provider route acceptance is not yet verified. Music still lacks real metadata/controls; optional media-session/notification-access integration awaits user choice, and no listener/access grant has been added.
- No new Spotify play/pause/resume cycle here; digital output-mix source is not Spotify-only PCM isolation. iOS/terms/distribution feasibility remains open; no microphone fallback or synthetic spectrum.
