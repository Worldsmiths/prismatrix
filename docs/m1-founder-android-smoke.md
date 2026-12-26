# M1 founder Android smoke (manual)

Human sign-off for Prismatrix engine + phone UX migration (M1). **Not a CI gate.**

## What CI already proves

| Layer | Green means | Does **not** prove |
| --- | --- | --- |
| `:game:test` + Fake matrix | Tap paths, FIT remap, gutter miss, settings FakeSave, scene hops | Pixels, touch feel, GPU drivers |
| `android-debug-packaging` | Debug APK assembles; `ws-ship-marker.txt` in artifact | Playable on your phone |
| Desktop headed `:desktop:run` | Pitch board + keyboard Verify (V8) | Phone chrome density |

**Fake ≠ visual ≠ device.** Treat a green packaging job as packaging only, not “phones Done.”

## Get a build on device

### CI artifact (recommended)

1. Open the latest green **CI** run on branch `implement/prismatrix-m1-t8` (or the integration PR).
2. Job **`android-debug-packaging`** → download artifact **`prismatrix-android-debug-apk`**.
3. Install on a **portrait** phone or emulator (`adb install -r …apk`).

### Local (optional)

```bash
export WORLDSMITHS_ENGINE_ROOT=/path/to/worldsmiths   # engine @ pin in ci.yml
./gradlew :android:assembleDebug
# APK under android/build/outputs/apk/debug/
```

Use engine checkout at `WORLDSMITHS_ENGINE_REF` in `.github/workflows/ci.yml` (portrait-lock DSL may be ahead of `main` until merged).

**Target surface:** portrait ~**360×640** logical (FIT letterbox on wider/taller screens is expected).

---

## M1 — Puzzle W1: place, Test Fire, tap Verify

Maps to plan **M1**; AC3–AC5.

1. Launch app → **Hub** (`Prismatrix` title; buttons **Puzzle**, **PvP**, **Settings**).
2. Tap **Puzzle** → **World Select** (`01` … `05`, **Back**).
3. Tap **`03`** → level `levels/w1/03.json` loads; board under pitch; tray shows `/` and `\`.
4. Tap **`/`** or **`\`** in tray, then empty cells until **remaining mirrors** is **0**.
5. Tap a **filled** player cell → mirror returns to inventory (count goes up).
6. Tap a **border port** → sticky **Test Fire** beam on merged board (puzzle only; does **not** start PvP).
7. With inventory spent, tap **Verify** (on-screen button, ≥48 logical min-hit). **Enter** / **V** should still Verify on hardware keyboard if attached.
8. Expect Verify **OK** or **FAIL** per placement; Verify disabled while mirrors remain.

**Pass:** Steps 2–7 without keyboard. Test Fire is puzzle port tap, not PvP **Fire**. Port pick now includes expanded slop shared with PvP (`BoardPlane.portAt`); re-sign this port tap after the T4 placement slice.

**Back / Esc:** On-screen **Back** (play chrome) returns to Hub without a keyboard. Desktop **Esc** still returns to Hub.

---

## M2 — Local PvP vs AI: restyled loop (founder PvP Done)

Maps to plan **M23** / T7 **AC23** / **V22**. This is the extended portrait Android smoke after art restyle. **Packaging a debug APK is not phone Done.** A green `android-debug-packaging` job does not sign this checklist.

Human check on a **portrait** device. Fake tests are not pixels. Restyle uses Theme colors, Panel nine-slice, albedo maps, and stronger emissive on current facades. Bloom / PBR / TraySlot / Net stay engine-next.

### Match settings knobs

1. Hub → **PvP** → **Match settings**. Confirm exclusive radios: **Novice** / **Tactician**, **RYB** / **RGB**, **8×8** / **6×6**, **Orbs Only** / **Orbs + Mirrors**, **Unlimited** / **3** / **5**, setup **Off** / **30s**, match **Off** / **3 min**, history **Full** / **Last 3** / **Blind**. Selected choice stays enabled and labeled.
2. Defaults: Novice, RYB, 8×8, Orbs Only, unlimited, untimed, history **Full**. **Start** and **Back** stay reachable without scrolling past them.
3. Tap **Start** on defaults → Classic 8×8 match.

### 8×8 and 6×6 placement + port taps

4. On **8×8**, place 3 orbs and 4 mirrors from the tray. Remaining counts stay visible; **Ready** stays disabled until 3+4. Tap a **port** for **Practice — local preview**.
5. Leave that match (Confirm Leave → **Leave** → Hub). Open Match settings, choose **6×6**, **Start**, and place 3+4 again.
6. During live play with history **Full**, tap a **B-side port** to Practice or Fire. The port selects; the bottom tray and verbs do not cover that port.

### Miss banner, Confirm Leave, Full history, result

7. On the human turn, **Guess** incorrectly. Banner **Guess incorrect — turn lost** shows; the turn ends with no bonus Fire.
8. History default **Full** lists own shots with entry, exit or ABSORB, and color. Opponent log stays hidden.
9. **Leave**, Escape, or Android **Back** mid-match opens Confirm Leave with **Stay** and **Leave**. Stay keeps the match. Leave returns to Hub. Opponent secret stays hidden.
10. Finish a match (win, lose, or forfeit). Result modal shows **You win** or **You lose**, reason, **Rematch**, and **Hub**. Android Back does not dismiss the result. **Rematch** starts a fresh match on the same settings; **Hub** returns to Hub.

**Pass:** knobs, 6×6 and 8×8 placement, port taps, miss banner, Confirm Leave, Full history, and result Rematch or Hub all work on-screen.

---

## M3 — Settings persist + FIT gutters + host insets

Maps to plan **M3** / T2 **M22**; AC8–AC10 and Puzzle/menu gutters after host insets.

Human check on a **portrait** device. Fake overlay tests are not pixels.

### Settings persist

1. Hub → **Settings** → change **music** toggle, **volume** slider, tap **locale** toggle (label from strings table).
2. Leave Settings (**Back**), then **fully stop** the app (swipe away / force-stop).
3. Cold start → **Settings** → values match step 1.

(App also flushes Save on `pause()`; cold start is the strictest check.)

### FIT gutters

1. On a puzzle or PvP board, note letterbox **black bars** if the device aspect ≠ 9:16.
2. Tap inside the **pitched board** → place or port select still works.
3. Tap a **letterbox gutter** (outside content, inside window) → **no** place, **no** crash.

Menus/chrome should stay sharp (overlay at graphics size); board stays FIT logical.

### Host safe insets (re-sign after engine 8bf8ee55)

Overlay chrome now uses `graphics.safeInsets()` and keeps scale `width/360`. Check a portrait phone with a cutout or status bar:

1. **Hub:** title **Prismatrix** and **Puzzle** / **PvP** / **Settings** are fully visible, not clipped by the cutout or home indicator. Each button still opens its destination.
2. **Puzzle:** tray, **Verify**, and **Back** stay inside the safe area. **Back** still returns to Hub. Board FIT gutters from the previous subsection still miss without placing.
3. **Settings:** title, music/volume/locale, and **Back** stay inside the safe area and remain tappable.

**Pass:** Hub, Puzzle, and Settings chrome is not clipped; Puzzle Back still returns to Hub.

---

## Desktop regression (optional, same migration)

[`STRATEGIC_PLAYBOOK.md`](../STRATEGIC_PLAYBOOK.md) **Part 6 — V8** remains the headed desktop checklist (goal pads, lock mark). M1 Android steps above are the **phone Done** gate.

---

## Sign-off

| Test | Date | Device / emulator | Pass |
| --- | --- | --- | --- |
| M1 Puzzle | | | |
| M2 PvP | | | |
| M3 Settings + gutters + insets | | | |

When all three pass on a real portrait device or emulator, founder phone smoke is **Done** for this increment (still excludes online Net, itch HTML, iOS CI). M2 is PvP Done only after the extended restyled loop is signed. A packaged APK alone is not that sign-off.

## Engine gaps (not blocking)

Overlay bind now passes host `graphics.safeInsets()` and keeps `width/360` scale. Art restyle uses Theme colors, Panel nine-slice, albedo maps, and stronger emissive. Bloom, PBR, TraySlot, and Net stay engine-next. Android M2 / M3 stay founder device checks.