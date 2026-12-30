# AspectX 0.5.3

Game display management utility for POCO F4 (Android 14), using Shizuku. By Muhammad Nazriel.

Experimental: a game runs on a separate virtual display that AspectX shows full screen. Your phone's own resolution and density are never changed.

## Use
1. Start Shizuku (ADB, not root) and grant AspectX permission.
2. Open a game from Home or Game Library, save its profile, then **Launch with profile**.
3. Home and Recent Apps pause the session. To end it, remove AspectX from Recents. Back goes to the game.
4. To stop using the modification, use **Launch normally** or **Reset to default**.

If the game closes and leaves a black screen, swipe Home and remove AspectX from Recents.

## Build
JDK 17, Android SDK 34, Gradle 8.7:

`./gradlew testDebugUnitTest lintDebug assembleDebug`

CI uploads the APK as the `AspectX-debug` artifact. See `RELEASE_NOTES.md` for limitations and `FEASIBILITY.md` for the display approaches.

## Device checklist
- [ ] Shizuku tab shows shell identity and four OK checks
- [ ] Game launches with the saved profile; touch and multi-touch work
- [ ] Status and navigation bars stay hidden
- [ ] Game Turbo does not reappear on each touch
- [ ] Recent Apps and back again resumes without a restart; audio resumes
- [ ] After removing from Recents, `dumpsys display` shows no active `AspectX-test`
- [ ] `wm size` and `wm density` are unchanged
