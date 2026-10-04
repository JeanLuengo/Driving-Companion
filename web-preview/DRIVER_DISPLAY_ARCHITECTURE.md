# Driver Display / Instrument Cluster

## Architecture

`performancePage()` is the Driver Display root. It composes five instruments in this order: `CONTEXTO`, `VELOCIDADE`, `MOTOR`, `TEMPERATURAS`, `COMBUSTÍVEL`.

Shared SVG math lives in `normalizeGaugeValue()`, `valueToAngle()`, `polarToCartesian()`, `createArc()`, and `gaugeTicks()`. Analog faces (RPM, speed, boost, fuel) go through `analogFace()` / `needleMarkup()`. Temperatures use opposed semicircles. The leftmost pod (`contextMode`) cycles `trip → clock → navigation → music` with `‹ ›`; this build’s default face is Trip.

`liveTelemetry` holds readings only. `vehicleGaugeConfig` holds ranges and zone limits (including `speed`). `vehicleCapabilities.supportsBoost` hides the boost sub-gauge. `renderVehicle()` is the single update path: needles, arcs, and text share the same normalized value. Missing numbers render as `—`. Mood/`--accent` remains dynamic; cluster bezels stay neutral.

## Gauge configuration

Edit `vehicleGaugeConfig` in `app.js`:

- `rpm.max`, `rpm.warningStart`, `rpm.redlineStart`, `rpm.majorStep`, `rpm.minorStep`
- `speed.min`, `speed.max`, `speed.majorStep`, `speed.minorStep`
- `boost.min`, `boost.max`, `boost.majorStep`, `boost.minorStep`
- `oilTemp` / `coolantTemp` min, max, warningStart, criticalStart
- `fuel.tankCapacityLiters`, `fuel.reserveThresholdLiters`

## Visual fidelity report

Compared against TARGET_REFERENCE (format only; live color/values are dynamic).

### CONTEXTO
Status: close on format
Remaining differences: Trip grid, highway glyph and `‹ ›` match TARGET language. Clock / nav / music stay compact in-gauge faces.

### VELOCIDADE
Status: close
Remaining differences: 0–300, internal `km/h` / `VELOCIDADE`, thin pivot needle. Minor tick density is slightly lower than the TARGET crop.

### MOTOR
Status: close
Remaining differences: Dominant tach, gear, redline, nested analog boost with 0 / 0.5 / 1.5. The `1` tick sits under the digital 0.40 because the live range is 0–2, not 0–1.5.

### TEMPERATURAS
Status: close
Remaining differences: Opposed oil/water fills, no extra needle/crosshair, center ÓLEO / ÁGUA / BATERIA. Scale 50/150 sit slightly closer to the list than in the TARGET crop.

### COMBUSTÍVEL
Status: rebuilt (no longer the old overlay collision)
Remaining differences: E · 1/4 · 1/2 · 3/4 · F, reserve, % / L and stats are inside the SVG. The small outer slot still keeps stats tighter than the TARGET crop.

## UI recovery

- bottom navigation restored: `position:fixed`, height 94px, width 1010px, icons 25×25 on Home/Música/Navegação/Mais
- oversized element fixed: `iconSvg()` now has `width="24" height="24"` plus CSS max 25px (root cause, not overflow:hidden)
- global layout restored: `performance-layout.css` no longer makes nav `position:relative`, no longer sets shell `overflow:visible`, no longer hides statusbar/dev-controls
- pages restored: Home, Música, Navegação, Mais visually validated; page renderers for those routes were not edited
- CSS leakage fixed: cluster uses `.driver-display` / `.cluster-*` instead of `.five-dial-cluster` / `.five-instrument-row` so leftover GT3 rules in `styles.css` do not win

## Files changed

### Recovery/revert change

- `web-preview/app.js` — `iconSvg()` intrinsic 24×24; sparkline 180×54
- `web-preview/styles.css` — nav `.ui-icon` max 25×25 / flex 0 0 25px
- `web-preview/performance-layout.css` — removed `body.performance-active` nav/overflow/chrome overrides; shell may widen on Performance only, nav stays the original bar

### Performance-related change

- `web-preview/app.js` — isolated cluster markup, analog helpers, opposed temperature semicircles, fuel E–F, context mode cycle, speed in `vehicleGaugeConfig`
- `web-preview/performance-layout.css` — Driver Display geometry scoped to `.performance-page`
- `web-preview/index.html` — cache `?v=40` + `Cache-Control: no-store`
- `web-preview/e2e-check.mjs` — five faces, needle math, icon size ≤30px, context switcher, `performance-final.png`
- `web-preview/performance-final.png` — final widescreen capture
- `web-preview/DRIVER_DISPLAY_ARCHITECTURE.md` — this report

## Unrelated pages protection

Pages restored: Home, Música, Navegação, Mais (Configurações/Diagnóstico reachable from Mais, not restyled)

Pages visually validated: Home, Música, Navegação, Mais, Performance

Pages modified after recovery: NONE

## Validation

```text
node --check app.js            PASS
node --check e2e-check.mjs     PASS
node e2e-check.mjs             PASS
build                          NOT AVAILABLE
lint                           NOT AVAILABLE
typecheck                      NOT AVAILABLE
```

No package manifest exists in this static prototype.

## Acceptance checklist

- [x] Five instruments, order CONTEXTO | VELOCIDADE | MOTOR | TEMPERATURAS | COMBUSTÍVEL
- [x] MOTOR central and larger; context ≈ fuel; speed ≈ temperatures
- [x] Needles on the SVG pivot; bezels neutral; texts inside faces
- [x] RPM/speed/boost/fuel/temp ranges from config; boost respects `supportsBoost`
- [x] CONTEXTO Trip default; `‹ ›` cycles trip/clock/navigation/music
- [x] Temperatures as opposed semicircles, no giant crosshair
- [x] Fuel E / 1/4 / 1/2 / 3/4 / F, reserve, %, liters, consumption, odometer
- [x] Giant nav SVG fixed; 25px icons; 94px bar
- [x] Other pages validated then left untouched
- [x] Three visual passes (structure, fidelity, spacing)
- [x] E2E + syntax checks
- [ ] Pixel-identical TARGET crop (not claimed)
- [ ] Real OBD-II, maps, or media services (out of scope)

## Known limitations

- Fuel stats remain tighter than the TARGET crop because that instrument is the small outer slot and the live chrome (statusbar + bottom nav) uses vertical space the TARGET crop does not show.
- Context clock/nav/music are compact in-gauge summaries from existing demo data, not the full Music/Navigation pages.
- Trip time `01:42` and outdoor `35.0 °C` are demo constants; live fields use telemetry.
- Accent on needles/arcs follows Driving Mood by design; bezels do not.
