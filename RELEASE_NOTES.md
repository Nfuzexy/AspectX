# AspectX 0.5.3 (pre-release)

## Improvements
- Per-game profiles: resolution, aspect ratio, DPI, Stretch / Fit / Crop.
- Full-screen game session without overlays.
- About section with developer credit.

## Fixes
- Android Lint failure on virtual display flags.
- Game session no longer destroyed by Home or Recent Apps.
- Changes intended to stop touches moving focus off the game (Game Turbo reappearing); needs device confirmation.
- Less work per touch event.

## Known limitations
- Depends on hidden Android APIs; a system update can break it.
- Games may refuse a secondary display.
- Online games may flag or ban accounts for this technique. No safety is promised, and AspectX does not try to hide from anti-cheat.
- Only debug builds: no release signing. Each CI build may use a different debug key, so updating can require uninstalling first (profiles are lost).
- Latency, heat, battery and memory use are not measured.
