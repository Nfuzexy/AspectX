# Phase 4A feasibility

**Question:** real 4:3 to 20:9 stretch for one third-party game, no root, other apps unaffected?

**Answer: NOT PROVEN.** Neither yes nor no until the stretch lab and then a game are tested on the POCO F4.

| Approach | Needs | Whole display? | Unmodified game? | Non-uniform stretch? |
|---|---|---|---|---|
| `wm size` / `wm density` | Shizuku | Yes | Yes | No on AOSP (aspect preserved) |
| Game Mode / compat downscale | Shizuku | No | If the game allows | No, uniform |
| Aspect-ratio overrides | System setting | No | Yes | No, letterbox |
| `DisplayManager` public API | None | No | Cannot host other apps | Not for games |
| Virtual display + fixed-size SurfaceView | Shizuku shell, hidden APIs | No | Possibly | Expected yes (this PoC) |
| Task `SurfaceControl` transform | Shell, organizer APIs | No | Possibly | Unproven; may clash with SystemUI |
| SurfaceFlinger projection | Privileged, hidden | Yes | Yes | Unreliable, not attempted |

Root is not required by any row. Shizuku is not confirmed sufficient on HyperOS.

No global `wm size` test is included: it cannot meet the goal and adds restore risk.

## Still unsolved even if the test image stretches
- No touch forwarding to the virtual display, so a game is not playable yet.
- A game may refuse a secondary display, and anti-cheat may penalise it (ban risk).
- Latency, frame rate and heat are unmeasured.

## Realistic alternatives if it fails
Per-game uniform downscaling (no stretch), an in-game FOV/layout setting, or nothing. A global mode would not stretch on stock AOSP.

## POCO F4 test
1. In Developer options enable "USB debugging (Security settings)" if present; start Shizuku.
2. Home > Stretch lab > Record. Then Run stretch test.
3. Pass: cyan border touches all four screen edges, the circle is visibly wide (about 1.67:1), the text reads a non-zero display ID and 1440 × 1080, and the status shows scale 1.667 × 1.000.
4. Stop, then Record again: it must say Unchanged.
5. Run again and swipe AspectX away; check `adb shell dumpsys display | grep AspectX-test` is empty.
