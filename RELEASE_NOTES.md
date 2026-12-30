# AspectX 0.5.3 (release candidate)

## Improvements
- Per-game profiles: resolution, aspect ratio, DPI, Stretch / Fit / Crop.
- Full-screen game session without overlays.
- About section with developer credit.
- Environment-based release signing (see `RELEASE_SIGNING.md`).

## Fixes
- Audio dropout and delay (confirmed on device by the developer).
- Xiaomi Game Turbo reappearing on touch (confirmed on device by the developer).
- Game session no longer destroyed by Home or Recent Apps.
- Android Lint failure on virtual display flags.

## Compatibility
POCO F4, Android 14, Shizuku started through ADB. Other devices are untested.

## Known limitations
- Depends on hidden Android APIs; a system update can break it.
- Games may refuse a secondary display.
- Online games may flag or ban accounts for this technique. No safety is promised, and AspectX does not try to hide from anti-cheat.
- A session ends only by removing AspectX from Recents. If a game closes itself, the screen can stay black until then.
- Switching from a debug build to a signed release requires uninstalling first (profiles are lost).
- Latency, heat, battery and memory use are not measured.
