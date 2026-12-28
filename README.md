# AspectX — Phase 1 foundation

No display modification is implemented. Saved profiles are stored only.

## Status (0.3.1)
Phase 3 source complete, **not validated**. No APK has been built; Android types, AIDL, lint, the DataStore test and device behaviour are unchecked.
Saved 1440 × 1080 profiles are stored only and never applied.

## Build
- **GitHub Actions:** push this folder as the repository root, open Actions > build, download `AspectX-debug`.
- **Android Studio:** JDK 17, SDK 34, Gradle 8.7. Windows: `gradlew.bat testDebugUnitTest lintDebug assembleDebug`.

## Verification checklist
- [ ] `gradle testDebugUnitTest lintDebug assembleDebug` passes
- [ ] App opens on the POCO F4 with the navy theme; all three tabs work
- [ ] Shizuku stopped, running without permission, and granted each show the right message
- [ ] Installed games appear (PUBG Mobile, Free Fire)
- [ ] A profile and "Keep screen on" survive an app restart
- [ ] Diagnostics shows the display mode and log
- [ ] `adb shell wm size` and `wm density` are identical before and after use
- [ ] No AspectX service in `adb shell dumpsys activity services com.aspectx`

## Phase 2 checklist (on the POCO F4)
- [ ] CI build, unit tests and lint pass
- [ ] Shizuku tab is correct when Shizuku is uninstalled, stopped, ungranted, denied and granted
- [ ] Run checks shows `uid=2000(shell)` and four OK results
- [ ] After a run, `adb shell ps -A | grep aspectx:shell` shows nothing
- [ ] Stopping Shizuku updates the status without a crash
- [ ] `wm size` and `wm density` are unchanged

## Phase 3 device test
- [ ] All apps lists your launcher apps with icons; search works
- [ ] Games that declare the game category appear under Detected but are not selected until checked; non-games can be checked too
- [ ] Select and deselect games, restart the app: choices persist
- [ ] Home shows selected games; a profile switch survives restart and `wm size` is unchanged
- [ ] Launch opens the game; uninstall an added app and it disappears
- [ ] Shizuku tab checks still pass

## Phase 4B (0.5.0, unverified)
Game Library or Home > a game: set resolution, density and scaling, save, then "Launch with profile". This restarts the game on a virtual display inside AspectX.
"Applied" means the game was found on that display once, two seconds after launch. It does not prove the game renders or plays correctly. Profiles are always landscape.
Device test: run the Stretch Lab checks first, then an offline, non-competitive game. Check status, picture, multi-touch, Stop, and unchanged `wm size`. Online games may ban you.

## Phase 4C: immersive game session
StretchHostActivity (on the phone display) owns what you see. The virtual display belongs to the Shizuku service; the game's Activity runs on it.
To end a game session, swipe Home. Device checks:
- [ ] No status text or Stop button over the game; both still appear in Stretch Lab
- [ ] Status and navigation bars hidden; an edge swipe shows them briefly, then they hide again
- [ ] Touch and multi-touch work, including the bottom-right corner
- [ ] Back gesture: note whether it goes to the game or closes the session
- [ ] After swiping Home, `adb shell "dumpsys display | grep AspectX-test"` shows no active display and `com.aspectx:stretch` is gone
- [ ] `wm size` and `wm density` are unchanged
