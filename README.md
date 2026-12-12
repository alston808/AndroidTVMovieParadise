# TVFlix

A native Android TV app that browses movies and TV shows from [TMDB](https://www.themoviedb.org/) and plays titles from [CineSrc](https://cinesrc.st) inside the app. Everything works with a TV remote: D-pad, OK and Back.

TVFlix is a fork of [AndroidTVMovieParadise](https://github.com/halilozel1903/AndroidTVMovieParadise) by Halil OZEL, used under the MIT licence. The Leanback browsing UI comes from that project; the playback layer is new.

| | |
|---|---|
| Application ID | `com.example.tvflix` |
| Version | 1.0 (versionCode 1) |
| Min SDK | 24 |
| Target SDK | 36 |
| Language | Java 17, English only |
| UI toolkit | AndroidX Leanback |

## What changed from the base project

| Area | Before | Now |
|------|--------|-----|
| Playback | `PlayerActivity`: YouTube trailer embed | `WatchActivity`: full-screen chromeless CineSrc WebView |
| Details action | "WATCH TRAILER" | "PLAY" (movie) / "PLAY" last episode (TV) |
| TV details | Overview, cast, recommendations | Plus a Seasons row of chips and an Episodes row |
| Home | Eight TMDB rows | Plus Continue Watching, My List and a Settings card |
| Storage | None | Continue Watching, My List, last episode and settings in SharedPreferences |
| Settings | None | TMDB key, accent colour, embed host, clear history, clear My List |
| Branding | Paradise logo, screenshots, Turkish strings | New TVFlix banner and icon, one language |

Kept from the base project: home rows with pagination and a focus backdrop, the four movie rows, the four TV rows, details with cast/genres/recommendations, search, the genre grid, person pages, the focus glow, skeleton and retry cards, and the TMDB key from `local.properties`.

The Java package stays `com.halil.ozel.movieparadise`. Only the application ID is `com.example.tvflix`. A full package rename would touch every Dagger and `R` reference in the fork for no user-visible gain.

## Playback

`ui/watch/WatchActivity` shows a full-screen WebView with no chrome.

- Movie: `https://cinesrc.st/embed/movie/{tmdbId}`
- TV: `https://cinesrc.st/embed/tv/{tmdbId}?s={season}&e={episode}`
- Every URL carries `color=%23e50914`, `autoplay=true`, `autonext=true`, `seek=10`, `back=close` and `continueprompt=true`.
- A resume position adds `t={seconds}`.

WebView setup: JavaScript on, DOM storage on, `mediaPlaybackRequiresUserGesture(false)`, hardware acceleration on, `onShowCustomView` / `onHideCustomView` handled for fullscreen.

- Back sends a `cinesrc:command` "pause" message to the page, then closes the screen.
- A spinner covers the page while it loads.
- A network error or a `cinesrc:error` event shows an error card with "Try again".
- A "Reload" chip sits in the top corner and is reachable with the D-pad.

`ui/watch/PlayerBridge` is the `@JavascriptInterface` bridge. On every page finish it injects a listener for `cinesrc:timeupdate` `postMessage` events (and plain HTML5 `video` events) and forwards `currentTime`, `duration`, pause, play and error to the app.

## Episodes

On a TV details screen the Seasons chips come from `/tv/{id}`. The Episodes row comes from `/tv/{id}/season/{n}` and shows the still, the number, the title and the runtime. OK plays that episode. The last season and episode of each show are remembered and restored next time.

## Continue Watching and My List

- Home shows Continue Watching above the TMDB rows.
- Position is saved every ten seconds, on pause, on Back and when the screen closes.
- The card shows the watched percentage and the time left.
- A long press on any card adds or removes that title from My List. Long press again to remove it.
- My List is a Home row that stores the card itself, so the existing movie and TV presenters are reused.

Both lists are local only: `SharedPreferences` through `data/library/LibraryStore`. No login and no account.

## Settings

Open the last card on the Home screen ("Settings").

| Setting | Behaviour |
|---------|-----------|
| TMDB key | Shows the active key masked. Paste a 32-character v3 key to replace the build key, or go back to the build key. |
| Accent colour | Five swatches. The accent marks focus and Play. |
| Server | Switches between `cinesrc.st` (default) and `www.cinesrc.st` (alternate). |
| Clear Continue Watching | Asks for confirmation first. |
| Clear My List | Asks for confirmation first. |

### Casting

A WebView cannot send a cross-origin iframe to a Cast device, and this app does not add a fake cast button. Settings says it plainly: "Casting is not supported on this device. Use the TV's own screen mirroring." If the CineSrc player shows its own cast button inside the page, it is left alone.

## Look

Near-black base (`#080B12`), warm white text (`#F6F2EA`), one accent (`#E50914`) used only for focus and Play. Posters are 2:3, backdrops 16:9, corners 8dp, no hover states, tap targets 48dp or larger, body text 18sp or larger.

## Build and run

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The app appears in the Leanback launcher only, and runs on an Android TV emulator or device with a remote.

### TMDB key

Use the **API Key (v3 auth)**: the 32-character key from your TMDB account (Settings → API). The long JWT "API Read Access Token (v4 auth)" does not work here, and Settings rejects anything that is not 32 characters.

Put it in `local.properties` (git-ignored), which beats every other source:

```properties
sdk.dir=/path/to/Android/Sdk
TMDB_API_KEY=your_32_character_v3_key
```

The build reads `TMDB_API_KEY` from (in order) a Gradle property, `local.properties`, or the environment. See [`local.properties.example`](local.properties.example). No key is stored in the repository, in Java or in `build.gradle`, so a clone without a key compiles and runs, shows the empty rows with a retry card, and asks for a key in Settings.

You can also paste a key at runtime in Settings. It overrides the build key until you choose to go back to the build key.

## Release workflow (APK on GitHub Releases)

[`.github/workflows/release.yml`](.github/workflows/release.yml) builds an APK and attaches it to a GitHub Release. Yes, this works without a signed keystore: it then publishes a debug-signed APK.

Triggers:

- Push a tag that starts with `v`, for example `git tag v1.0.0 && git push origin v1.0.0`.
- Or run the workflow by hand (`workflow_dispatch`) and give a tag name.

To publish a properly signed release APK, add these repository secrets:

| Secret | Meaning |
|--------|---------|
| `KEYSTORE_BASE64` | Your keystore, base64 encoded (`base64 -w0 release.keystore`) |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Key alias |
| `KEY_PASSWORD` | Key password |
| `TMDB_API_KEY` | Optional TMDB key for the build |

Without them the workflow builds `app-debug.apk` and attaches it as `tvflix-debug.apk`. `app/build.gradle` reads the same values from `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`, so a local signed build uses the same variables.

### Creating the keystore

A keystore is a file with one key pair. Android uses it to sign the APK/AAB; nobody can update the app on a device or in Play without it. Make one keystore for this app and keep it forever: losing it means you cannot publish an update under the same app (unless Play App Signing holds the app key for you, in which case you only need the upload key).

[`scripts/create_keystore.sh`](scripts/create_keystore.sh) walks you through it:

```bash
chmod +x scripts/create_keystore.sh
./scripts/create_keystore.sh
```

Equivalent manual command:

```bash
keytool -genkeypair -v \
  -keystore release.keystore \
  -alias tvflix \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -storetype PKCS12 \
  -storepass YOUR_STORE_PASSWORD \
  -keypass YOUR_KEY_PASSWORD \
  -dname "CN=Your Name, O=Your Org, C=US"
```

Rules for the file:

- Never commit `release.keystore` or `.jks`. `.gitignore` already covers `*.jks` and `*.keystore`.
- Keep a backup of the file and both passwords somewhere outside the repo (a password manager).
- The alias, store password and key password are the three things you will need again.

### GitHub secrets for a signed release

```bash
base64 -w0 release.keystore | gh secret set KEYSTORE_BASE64
gh secret set KEYSTORE_PASSWORD
echo -n tvflix | gh secret set KEY_ALIAS
gh secret set KEY_PASSWORD
gh secret set TMDB_API_KEY
```

Then `git tag v1.0.0 && git push origin v1.0.0`. The workflow decodes the keystore, runs `assembleRelease bundleRelease`, and attaches `tvflix.apk` and `tvflix.aab` (both signed) to the release, so the same run gives you the file for GitHub and the file for Play. Without the four keystore secrets it still publishes, but as a debug APK only.

Local signed build:

```bash
export KEYSTORE_FILE=$PWD/release.keystore KEYSTORE_PASSWORD=... KEY_ALIAS=tvflix KEY_PASSWORD=...
./gradlew assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

`./gradlew signingReport` shows the fingerprints of every build variant, which is the quickest way to confirm the release variant is signed with your key.

### Google Play

Play does not accept an APK for a new app: upload an App Bundle. With Play App Signing, Google holds the app signing key and your keystore is the **upload key**:

```bash
./gradlew bundleRelease
# app/build/outputs/bundle/release/app-release.aab
```

Create the app in Play Console, enable Play App Signing, then upload that `.aab`. Keep the same keystore for every later upload. Note the target device: this is a TV-only app (`android.software.leanback` is required), so it belongs in a TV track, not on phones.

## Files touched

### New

| File | Why |
|------|-----|
| `ui/watch/WatchActivity.java` | Full-screen CineSrc player, Back-to-pause, spinner, error card, reload chip, progress saving |
| `ui/watch/PlayerBridge.java` | `@JavascriptInterface` bridge for `cinesrc:timeupdate`, pause, play and error events |
| `ui/watch/PlaybackUrl.java` | Movie/TV embed URL and parameter builder (unit tested) |
| `ui/watch/PlaybackLauncher.java` | Intents that open the player for a movie, an episode, or a saved entry |
| `ui/settings/SettingsActivity.java` | Remote-friendly settings screen |
| `ui/tv/SeasonChipPresenter.java` | Season chips |
| `ui/tv/EpisodeCardView.java`, `ui/tv/EpisodePresenter.java` | Episode cards: still, number, title, runtime |
| `ui/main/ContinuePresenter.java`, `ui/main/ContinueCardView.java` | Continue Watching cards with a progress bar |
| `ui/main/MyListPresenter.java` | One presenter for the mixed movie/TV My List row |
| `ui/main/SettingsCardPresenter.java`, `ui/main/SettingsCardView.java`, `ui/main/SettingsItem.java` | The Settings entry card |
| `data/library/LibraryStore.java` | Local storage for Continue Watching, My List, last episode and settings |
| `data/library/ContinueItem.java`, `data/library/MyListEntry.java` | Stored models |
| `data/models/Season.java`, `Episode.java`, `SeasonResponse.java` | Season and episode data |
| `ui/base/AccentTheme.java` | The five accent colours |
| `ui/base/CardLongPressListener.java` | Long-press hook for the My List toggle |
| `res/layout/activity_watch.xml`, `activity_settings.xml` | New screens |
| `res/layout/card_episode.xml`, `card_continue.xml`, `card_settings.xml` | New cards |
| `res/drawable/panel_background.xml`, `badge_background.xml`, `tv_focus_chip_selected.xml` | Error panel, episode badge, selected chip |
| `res/drawable/banner.png`, `mipmap-*/ic_launcher.png`, `res/drawable/ic_splash.png` | New TVFlix 320x180 banner and icon set |
| `.github/workflows/release.yml` | APK on GitHub Releases |
| `app/src/test/.../PlaybackUrlTest.java` | URL contract tests |

### Changed

| File | Why |
|------|-----|
| `app/build.gradle` | `applicationId com.example.tvflix`, version 1.0, optional release signing |
| `settings.gradle` | Project name TVFlix |
| `AndroidManifest.xml` | `WatchActivity` and `SettingsActivity` replace `PlayerActivity` |
| `ui/detail/DetailFragment.java` | Play action instead of the trailer action |
| `ui/tv/TvDetailFragment.java` | Seasons, episodes, Play action, last-episode memory |
| `ui/main/MainFragment.java` | Continue Watching, My List and Settings rows; long press; accent; refresh on resume |
| `ui/main/MainContract.java` | Row IDs for the local rows |
| `ui/movie/MovieCardView.java` | Shared poster/title binding for the My List row |
| `ui/movie/MoviePresenter.java`, `ui/tv/TvShowPresenter.java` | Long-press callbacks |
| `ui/common/RowLoadingHelper.java` | Selector for the mixed My List row |
| `data/models/TvShow.java`, `data/api/TheMovieDbAPI.java` | Seasons field and `/tv/{id}/season/{n}` |
| `data/api/ApiKeyInterceptor.java`, `App.java` | Runtime TMDB key override from Settings |
| `dagger/modules/HttpClientModule.java` | Still image URL |
| `res/values/strings.xml`, `colors.xml`, `dimen.xml` | New text, accent, dimensions |
| `README.md` | This document |

### Removed

| File | Why |
|------|-----|
| `ui/player/PlayerActivity.java`, `res/layout/activity_player.xml` | Replaced by `WatchActivity` |
| `ui/detail/TrailerHelper.java`, `TrailerHelperTest.java`, the YouTube `<queries>` block | The app no longer hands off to YouTube |
| `res/values-tr/strings.xml` | One language, as required |

## Checks

Run before finishing:

```bash
./gradlew assembleDebug lintDebug testDebugUnitTest
```

### What was checked here

- `assembleDebug`, `testDebugUnitTest` and `lintDebug` pass: 7 unit tests, 0 failures, 0 lint errors.
- The APK reports `package name='com.example.tvflix' versionName='1.0'` and installs with `adb install -r` on a TCL Android 14 (API 34) TV over wireless ADB.
- The app appears in the Leanback launcher and starts from it.
- Home rows load from TMDB with posters and backdrops; D-pad right into a row, OK on a poster opens the details screen; details shows a PLAY button.
- PLAY opens the CineSrc embed inside the app: the page loads its own "Fetching Media / Trying streaming servers" screen over the film artwork, with no browser chrome.
- Back from the player returns to the details screen, and Back again returns to Home.
- The player has its own control bar: time, -10s, Play/Pause, +10s and Reload. Up from the picture opens it, Down goes back to the page, and it fades out when it is not used.
- The page turns its subtitles on by itself and draws them over the middle of the picture, so the app keeps text tracks hidden.
- TV details: the seasons row switches seasons (Season 2 loads its own episodes), and the episode row shows still, number, title and runtime.
- Season 2, episode 3 pressed on the TV loads `https://cinesrc.st/embed/tv/22980?s=2&e=3&color=%23e50914&autoplay=true&autonext=true&seek=10&back=close&continueprompt=true`.
- The last season and episode survive a restart: reopening the show and pressing PLAY went straight to season 2, episode 3.
- Long press on a card added that title to My List, and the My List row appeared on Home with the card.
- Settings opens, shows the active key masked, saves a new accent from the five swatches, lists the server row, and both Clear actions ask for confirmation first.
- The Continue Watching row renders with the poster, the title, "22% watched" and an accent progress bar.
- The headers panel stays dark and the accent is limited to the search affordance, focus rings and progress.

Four defects were found and fixed this way:

1. `WatchActivity` crashed on launch: it used `Theme.Leanback` with `AppCompatActivity`. It has its own AppCompat theme now.
2. The headers panel was painted solid red because the accent was also set as the brand colour.
3. `SettingsActivity` crashed for the same theme reason. Same fix.
4. Season chips did nothing on OK. Leanback sends row clicks to `OnItemViewClicked`, not to the chip's own `OnClickListener`, so the season never changed. The fragment now handles `Season` clicks, and the TV switched to season 2 on the device.

### What could not be checked here

- Actual video playback: the CineSrc page reached its source-selection screen, but no stream was played to the end, so the poster frame, buffering and autoplay behaviour are unverified.
- Continue Watching being written from real playback. The save path needs `cinesrc:timeupdate` or HTML5 `timeupdate` events from a running video, and the show used for the test never found a stream: the page stayed on "Fetching Media". The row itself was checked with one seeded entry.
- That Back pauses the video: the command is sent to the page before the screen closes, but the page's reaction could not be observed.
- The airplane-mode error card. Enabling airplane mode cut the wireless ADB link before a screenshot could be taken; the retry cards were seen when the network briefly dropped, and the same card appears in the player on `onReceivedError`.
- The exact `postMessage` names, the `cinesrc:error` payload and whether `www.cinesrc.st` works. The bridge also listens to plain HTML5 `video` events as a fallback, and Settings switches the host back.
- Whether the Reload chip can be reached with Up from a page that handles the D-pad itself.
- Accent colour on Leanback's internal action buttons: it is applied to the search affordance, the selected season chip and focus rings, but the PLAY button uses the Leanback style.
- `bundleRelease` and the release workflow on GitHub.

## Licence

MIT. The original copyright notice is kept in [`LICENSE`](LICENSE): Copyright (c) 2023 Halil OZEL.
