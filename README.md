# SlopFilter (v1, rules-first)

An Android digital-wellbeing app that covers low-quality, mass-produced AI "slop" in Instagram Reels.

v1 hides a Reel automatically **only by rules the user writes**:

- creators on the user's blocklist
- Reels Instagram labels with "AI info" (optional switch)
- captions or hashtags matching the user's keywords. Keywords match whole words, so `ai` does not match "said". `ai*` matches the start of a word ("aiart"), and `#aiart` matches that exact hashtag.

Ads are never covered. The app never taps, swipes or changes anything in Instagram, and nothing leaves the phone.

Left out of v1: the ML "possibly slop" badge, automatic gestures, "Not interested" taps, screen capture and a shared blocklist.

## How it works

| Part | File |
| --- | --- |
| Accessibility service, scoped to `com.instagram.android`, no gestures | `service/SlopAccessibilityService.kt`, `res/xml/accessibility_service_config.xml` |
| Turns on-screen text into handle, caption, hashtags, AI label, ad flag | `domain/ReelTextParser.kt` |
| Rule engine (pure Kotlin, unit tested) | `domain/RuleEngine.kt` |
| Blocklist and keywords (Room), switches (DataStore) | `data/` |
| Tap-to-reveal cover with "Block @creator" (`TYPE_ACCESSIBILITY_OVERLAY`, no draw-over-apps permission) | `overlay/OverlayController.kt` |
| Prominent disclosure, rules, blocklist, keywords and debug screens (Compose) | `ui/` |

The cover fills the top 75% of the screen so you can still swipe to the next Reel below it.

## Build

1. Open the folder in Android Studio (Ladybug or newer) and let Gradle sync.
2. Run unit tests: `./gradlew testDebugUnitTest`
3. Plug in your phone with USB debugging on and press Run, or `./gradlew installDebug`.

## Test on the phone

1. Open SlopFilter, read the disclosure, tap **I agree**.
2. Tap **Open Accessibility settings** and turn on **SlopFilter Reel reader**.
3. Open Instagram Reels, then come back to the **Debug** tab and check that the handle, caption and AI label were read. If they say "not found", expand **Show raw texts** and adjust the id hints in `ReelTextParser.kt`.
4. Add a creator you see to the **Blocklist**, go back to Reels and confirm their Reels get covered.
5. Tap **Show it anyway** and confirm that Reel stays visible; swipe to the next one.
6. Add the keyword `ai` and confirm a Reel whose caption says "said" is not covered, while one saying "made with AI" or tagged `#ai` is. Then try the **Hide AI-labelled Reels** switch on a Reel that shows "AI info".
7. Leave Instagram while a Reel is covered and confirm the cover disappears.
8. Check a sponsored Reel is never covered.
