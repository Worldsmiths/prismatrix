# Prismatrix

Outside-consumer Worldsmiths game (includeBuild of unpublished engine). **Playable for Puzzle World 1** on desktop: load packaged W1 levels (`goals` + `mirrorBudget`), place `/` and `\` on the live board, Test Fire ports, and Verify against Trace. Product intent lives in [`GDD.md`](GDD.md); author patterns in [`STRATEGIC_PLAYBOOK.md`](STRATEGIC_PLAYBOOK.md). The in-engine canary remains `samples/relay` in Worldsmiths; do not treat this tree as that canary.

## Play Puzzle W1

```bash
export WORLDSMITHS_ENGINE_ROOT=/path/to/worldsmiths   # if not ../worldsmiths
./gradlew :desktop:run
```

Hub → **Puzzle** → **World Select** → pick levels **`01`–`05`**. Tap tray `/` or `\` then an empty cell to place; tap a filled player cell to return a mirror; tap a border port for sticky **Test Fire** on the merged board; tap **Verify** or press **Enter** / **V** when remaining mirrors (and orbs, if any) are 0.

## Phone play stack (M1)

Puzzle and PvP boards render in a **world pass** via engine **`d3()`** (pitched ortho camera, pick-ray, emissive geometry, instance TRS). **Menus and play chrome** use **UiKit** on the **overlay** pass at full **graphics** size. **`scenes()`** owns hub / world select / match settings / app settings / play hops. Board input and the world camera use **FIT** logical portrait **360×640** (`PlayMetrics`). CI pins a Worldsmiths SHA (`WORLDSMITHS_ENGINE_REF` in `.github/workflows/ci.yml`). Bar C rules below are unchanged.

## Bar C

- No direct `com.badlogicgames.gdx` dependency in `:game`
- No `com.badlogic.gdx` imports in game sources
- Transitive LibGDX via `ws-core` is OK

Enforce locally with `ci/assert-bar-c.sh`; CI runs the same gate on every push/PR.

## CI shape

CI runs **Bar C** + `:desktop:compileJava` + `:game:test`, plus a separate **`android-debug-packaging`** job that runs `:android:assembleDebug` and uploads a debug APK (with `ws-ship-marker.txt` asserted). There is **no** headed `:desktop:run` in CI.

A green Android packaging job is **not** phone play Done — founder smoke on device/emulator is still required for touch play sign-off. See [`docs/m1-founder-android-smoke.md`](docs/m1-founder-android-smoke.md) (M1–M3). **Fake matrix tests ≠ device pixels.**

## Requirements

- JDK 21+ to run Gradle
- A checkout of [Worldsmiths/worldsmiths](https://github.com/Worldsmiths/worldsmiths) (engine)
- Game module compiles for **Java 8** (`options.release = 8`)

## Engine path

| Context | Path |
| --- | --- |
| Local default | Sibling `../worldsmiths` |
| Override | `WORLDSMITHS_ENGINE_ROOT` or `-Dworldsmiths.engineRoot=...` |
| CI | Dual-checkout at `engine/` + `game/`; pin SHA in `.github/workflows/ci.yml` (`WORLDSMITHS_ENGINE_REF`) |

Uses bare `includeBuild` against the engine checkout (no `dependencySubstitution`).

## Local build

```bash
export WORLDSMITHS_ENGINE_ROOT=/path/to/worldsmiths   # if not ../worldsmiths
./gradlew :desktop:compileJava :game:test
```

## Soft Trace latency bench (optional)

HLD soft NFR: Trace p95 &lt; 0.5 ms headless on 8×8 (mirrors/orbs; no Splitter). This is a **showcase target**, not a CI fail gate. The harness prints p50/p95/max and only fails on an extreme multi-second wall timeout.

```bash
./gradlew :game:test --tests io.github.worldsmiths.prismatrix.optics.TraceLatencyBenchTest
```

Tagged `@Tag("bench")` in `TraceLatencyBenchTest` for optional tag filtering; default `:game:test` stays non-flaky.

## Founder smoke (manual — not CI)

| Checklist | Surface | Purpose |
| --- | --- | --- |
| [`docs/m1-founder-android-smoke.md`](docs/m1-founder-android-smoke.md) | Android APK / emulator | M1 phone migration Done (Hub, level select, tap Verify, PvP touch, settings, FIT gutters) |
| [`STRATEGIC_PLAYBOOK.md`](STRATEGIC_PLAYBOOK.md) **Part 6** | Desktop `:desktop:run` | V8 headed regression (goal pads, lock mark, keyboard Verify) |

Phone path uses **FIT** logical 360×640, UiKit overlay chrome, and scene hops (Hub / World Select / Match settings / App Settings). CI Fake matrix covers tap/oracle logic only — not visual or device sign-off.

### Install debug APK

Download artifact **`prismatrix-android-debug-apk`** from a green **`android-debug-packaging`** CI run, or build locally:

```bash
export WORLDSMITHS_ENGINE_ROOT=/path/to/worldsmiths
./gradlew :android:assembleDebug
```
