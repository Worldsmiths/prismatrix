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

## M2 — Local PvP vs AI: restyled mock loop (founder mock Done)

Maps to plan **M20** / spec AC founder mock / **V20**. This is the portrait Android smoke after pin `288e561` and mock consume (T1–T6). **A green APK packaging job is not play Done.** A green `android-debug-packaging` job assembles a debug APK; it does not sign this checklist. Fake tests are not pixels and cannot sign founder smoke.

Human check on a **portrait** device (~360×640 logical). Install a debug APK built from this restyle. Bloom / PBR / TraySlot / Puzzle tray restyle / Net stay out of scope.

### Match settings: wrapping chips, RGB (hard), ghost Back

1. Hub → **PvP** → **Match settings**. Captions **Opponent**, **Palette**, **Board**, **Win**, **Guesses**, **Setup clock**, **Match clock**, and **History** read in caption color. Each exclusive choice is a wrapping filled chip, not a vertical ring list: **Novice** / **Tactician**, **RYB** / **RGB (hard)**, **8×8** / **6×6**, **Orbs Only** / **Orbs + Mirrors**, **Unlimited** / **3** / **5**, setup **Off** / **30s**, match **Off** / **3 min**, history **Full** / **Last 3** / **Blind**. The selected chip stays enabled and labeled.
2. **RGB (hard)** is visible. **Back** uses ghost chrome. Defaults: Novice, RYB, 8×8, Orbs Only, unlimited, untimed, history **Full**. **Start** and **Back** stay reachable without scrolling past them.
3. Tap **Start** on defaults → Classic 8×8 match. Optionally set Tactician, **RGB (hard)**, **6×6**, Orbs + Mirrors, **3** guesses, **30s** setup, **3 min** match, and **Blind**, then **Start**; the match uses those values.

### Placement: tray letters and icons, selected tray, remaining in TOP, Practice pill, SETUP Leave

4. On Classic RYB placement, the tray shows letters **R**, **Y**, **B**, **/**, and **\**. Each orb slot shows a tinted orb icon; each mirror slot shows a tinted mirror icon. Tap **Y**: that slot paints selected chrome distinct from the focus ring; the other tray slots stay unselected.
5. Leave or finish that match, open Match settings, choose **RGB (hard)**, **Start**. Placement tray orb letters are **R**, **G**, and **B**.
6. With 3 orbs and 4 mirrors still to place, **Orbs 3 left · Mirrors 4 left** is visible in the **TOP** dock. **Ready** stays disabled until 3+4. Tap a port: **Practice — local preview** uses a filled practice pill.
7. During placement, **Leave**, Escape, or Android **Back** opens Confirm Leave. Copy is **This abandons placement. The opponent board stays hidden.** **Stay** and ghost **Leave** are available. Stay keeps placement. Leave returns to Hub.

### Live play: history, B-side ports, miss banner, Incoming Fire, selected port, live Leave

8. Place 3+4 on **8×8** or **6×6** and **Ready**. During live play with history **Full**, tap a **B-side port** to Practice or Fire. The port selects; bottom tray and verbs do not cover that port. A tap on a history row or a TOP or BOTTOM dock does not select a board cell or port.
9. The selected port reads as the active port on the 38° board (gold, with the existing scale highlight). Tap **Fire**. The board lights entry and exit or shows **ABSORB**. The opponent path is not drawn. Opponent secret stays hidden.
10. History **Full** lists each own shot as a row with the path, a letter, and a circular color mark. Mix-color letters are the first uppercase letter of the palette color name (`Y` yellow, `O` orange, `C` cyan, `W` white / source). An absorb row hides the mark or shows **—**. The opponent log stays hidden.
11. Repeat with history **Last 3**: only the last three own shot rows stay. Repeat with **Blind**: no persistent log; the shot just fired still lingers with entry, exit or **ABSORB**, and color.
12. On the human turn after a complete deduction, **Guess** incorrectly. A filled banner shows **Guess incorrect — turn lost**; the turn ends with no bonus Fire.
13. When the opponent Fires at the human secret, the incoming beat shows **Incoming Fire** and **Your secret is being probed**. The full path is drawn on the human secret. **Continue** is required to dismiss it.
14. During live play, **Leave** opens Confirm Leave. Copy is **This abandons the match. The opponent board stays hidden.** Stay keeps the match. Leave returns to Hub.

### Result: deduction caption, ghost Hub, named forfeit

15. Finish a match (win or lose) after the linger beat. The player sees **Your deduction board**. Result modal shows **You win** or **You lose**, reason, **Rematch**, and ghost **Hub**. Android Back does not dismiss the result. The opponent secret stays hidden. **Rematch** starts a fresh match on the same settings; **Hub** returns to Hub.
16. Start a match with a **3 min** match clock and let that clock reach zero. Result reason is **Time forfeit · match clock**.
17. Start a match with a **30s** setup clock and let that clock reach zero during placement. Result reason is **Time forfeit · setup clock**.

**Pass:** wrapping chips, ghost Back / Leave / Hub, tray letters and icons, selected tray, history letter and color mark, Practice pill, miss banner, named forfeit, and the new captions all read on-screen on a portrait Android device. A green APK packaging job is not this pass.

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

When all three pass on a real portrait device or emulator, founder phone smoke is **Done** for this increment (still excludes online Net, itch HTML, iOS CI). M2 is founder mock Done only after the restyled mock loop is signed on a portrait Android device. A green APK packaging job is not play Done.

## Engine gaps (not blocking)

Overlay bind now passes host `graphics.safeInsets()` and keeps `width/360` scale. Art restyle uses Theme colors, Panel nine-slice, albedo maps, and stronger emissive. Bloom, PBR, TraySlot, and Net stay engine-next. Android M2 / M3 stay founder device checks.