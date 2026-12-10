# WRC Pulse

WRC Pulse is an Android Jetpack Compose rally companion prototype.

## UI in this source update
- Five-tab dark motorsport interface: Home, Rallies, Standings, People and News.
- Newsroom uses large editorial hero panels and a vertical feed. Headlines are fetched directly from the public Google News RSS search feed; tapping a story opens its original publisher link in the browser. Refresh, loading and error/retry states are included.
- Standings has Drivers and Teams segmented views styled around a featured championship header and ranked rows.
- Rallies has Upcoming and Past segmented views with a featured event panel and event list.
- People has Drivers and Co-drivers views.
- Home cards navigate to the relevant tabs.

## Data status — important
Only the News headlines are fetched from the internet in this build. The rally calendar, driver/co-driver lists, team entries and championship standings are still illustrative/local sample content. Points are intentionally not fabricated. This build does not yet provide live stage timing, full stage classifications, verified biographies, or a persistent offline Room cache. The visual layout should not be mistaken for live official results.

## Build
Use Android Studio with Android SDK 35 installed and JDK 17. From the project root, run:

```powershell
& "$env:USERPROFILE\.wrcpulse-tools\gradle-8.9\gradle-8.9\bin\gradle.bat" --no-daemon :app:assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.


## Current release data scope (v0.3.0)

- Rally calendar: 2027's 15-round calendar as announced by WRC. Event-specific itinerary, service park, surface, and entry-list details are not filled in unless confirmed by WRC.
- People: crew pairings currently listed on WRC's Teams & Drivers page. These are presented as the latest listed roster (2026 season); do not treat them as confirmed 2027 entries.
- News: fetched directly from a public Google News RSS search feed; original articles open in the browser.
- Detailed stage results, live timing, and official championship points are deferred.

Primary sources: https://www.wrc.com/en/calendar and https://www.wrc.com/en/teams-and-drivers
