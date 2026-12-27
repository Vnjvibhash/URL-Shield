# URL Shield

<p align="center">
  <img src="docs/featured.png" alt="URL Shield Feature Graphic" width="600" />
</p>

**URL Shield** (`com.asvk.urlshield`) is a lightweight, privacy-focused Android intermediary app that intercepts URLs before they open in another browser or app. It lets you inspect, clean, modify, scan, log, automate, and choose exactly how and where links open—with **no ads, no trackers, and no unnecessary permissions**.

Based on [TrianguloY/URLCheck](https://github.com/TrianguloY/URLCheck) (updated through upstream v3.5 / v3.6-pre2 fixes) with URL Shield's Material-inspired home interface, built-in URL tester, and visual browser badge selector.

---

## Download

All release APKs can be downloaded directly from GitHub Releases:

- **[Download Latest Release APK](https://github.com/Vnjvibhash/URL-Shield/releases/latest)**
- **[Browse All Releases & Changelogs](https://github.com/Vnjvibhash/URL-Shield/releases)**

---

## APK Overview

Verified against the compiled APKs (`aapt2 dump badging` and release output):

| Property | Value |
|---|---|
| **Application Name** | URL Shield |
| **Package / Application ID** | `com.asvk.urlshield` |
| **Version** | `1.0` (`versionCode` `1`) |
| **Minimum SDK** | Android 7.0 (`API 24`) |
| **Target / Compile SDK** | `API 37` (Android 17) |
| **Permission** | `android.permission.INTERNET` (used only on explicit user/module action) |
| **Languages** | English (default), Hindi (`hi`) |
| **Debug APK** | `app/build/outputs/apk/debug/app-debug.apk` (`2.0 MB` / `2,050,963` bytes) |
| **Release APK (unsigned)** | `app/build/outputs/apk/release/app-release-unsigned.apk` (`811 KB` / `830,574` bytes, R8 minified + shrunk resources) |
| **License** | [CC BY 4.0](LICENSE) |

---

## Key Features

- **4-Card Home Dashboard (`MainActivity`)**: Quick access to **Test**, **Modules**, **Settings**, **About**, and the sample URL tester, plus a top-bar **Check URLs from the clipboard** action.
- **Built-in URL Test Screen (`TestActivity`)**: Validate and launch any custom or sample URL directly through URL Shield's dialog pipeline.
- **Modular Inspection & Editing Pipeline (`MainDialog`)**: Intercepts `http`/`https` links (including mixed-case schemes), shared links (`ACTION_SEND`), selected text (`Open in URL Shield` via `PROCESS_TEXT`), clipboard links (`ShortcutsActivity` shortcut and Quick Settings tile), and common social/content hosts.
- **Automations Engine (`AutomationActivity`)**: Trigger module actions (`open`, `share`, `copy`, `ctabs`, `incognito`, `close`, `checkStatus`, `unshort`, `scan`, `webhook`, `drawer`, `toast`) automatically using regex, exclusion regex, and referrer rules.
- **In-App JSON Editor (`JsonEditorActivity`)**: Edit module configurations and automation rules with JSON validation, pretty-formatting, adjustable font size, and save/reset safeguards.
- **Backup & Restore (`BackupActivity`)**: Export and import `.ucbckp` ZIP archives with granular selection for preferences, internal files, secrets (API keys/tokens/logs), and cached hosts databases.
- **Theme, Placement & Locale Controls (`SettingsActivity`)**: Light, Dark, and Day/Night themes (with Material You dynamic colors on Android 12+), per-app locale switcher (`en` / `hi`), toggleable animations, customizable dialog width and screen gravity, and one-tap browser/link-handling setup.
- **Network Security Config**: Supports inspecting HTTP status redirects and trusts user-installed certificates (`network_security_config.xml`).

---

## Modules (18 Built-in)

Modules run in configurable order via **Modules**:

1. **Log (`log`)** — Records opened URLs locally with a configurable entry cap and built-in log viewer/editor.
2. **Input text (`text`)** — Highlights the URL host and query/fragment, with monospace support and an interactive cursor-positioned editor dialog.
3. **History (`history`)** — Tracks URL transformations during a session with first, back, forward, last, and jump-to-list navigation.
4. **Status code (`statusCode`)** — Sends an HTTP `GET` request (without following redirects) to report status codes and inspect or apply `Location` redirections.
5. **Unshortener (`unshorten`)** — Expands shortened URLs via [Unshorten.me](https://unshorten.me) with optional API token authentication.
6. **URL Scanner (`virustotal`)** — Scans URLs and checks reports using the VirusTotal v3 API with API key verification and detailed detection/category breakdowns.
7. **URL Cleaner (`clearUrl`)** — Strips tracking and referral parameters and resolves offline redirections using [ClearURLs](https://docs.clearurls.xyz/latest/specs/rules) rules (`data.minify.json`), with auto-apply, referral preservation, verbose output, and an in-app rule updater.
8. **Queries Remover (`removeQueries`)** — *[Deprecated]* Removes individual or all URL query parameters (superseded by **Uri parts**).
9. **Uri parts (`uriparts`)** — Decodes and groups scheme, user info, host, port, path segments, query parameters, and fragment to inspect, copy, promote to active URL, or remove.
10. **Pattern checker (`pattern`)** — Warns about or rewrites URLs with customizable regex rules (including non-ASCII phishing detection, uppercase domains, HTTP-to-HTTPS upgrade, malformed scheme fixes, privacy front-ends, Farside.link, Songlink, and pre-Android 11 regex capture fixes).
11. **Hosts labeler (`hosts`)** — Labels matching domains and subdomains against local or downloaded hosts lists (preconfigured with [StevenBlack's hosts](https://github.com/StevenBlack/hosts)).
12. **Webhook (`webhook`)** — Posts checked URLs to a custom HTTP endpoint using `$URL$`, `$TIMESTAMP$`, and `$REFERRER$` placeholders (includes presets for Custom JSON, Discord, Slack, and Microsoft Teams).
13. **Redirector (`redirect`)** — Rewrites matching hostnames with a visual rule editor and optional automatic redirect.
14. **Flags editor (`flagsEditor`)** — Inspects and overrides Android `Intent` flags before forwarding a link.
15. **Debug/Marker module (`debug`)** — Marks the insertion point for newly added modules and loads intent URI, resolved activities, `UrlData`, `GlobalData`, and referrer diagnostics on demand.
16. **Open and share (`open`)** — Features URL Shield's rounded browser selector with browser badges, multi-app picker popup, **Custom Tabs**, **Incognito** mode (Firefox & Chrome custom tab ephemeral browsing extra), rejected-app hiding, per-domain app sorting, **Copy**, and **Share**.
17. **Changelog (`changelog`)** — Notifies you after an app update and links to GitHub releases.
18. **Drawer (`drawer`)** — Collapses modules placed beneath it into an expandable drawer.

---

## Building from Source

### Requirements

- **JDK 17**
- **Gradle Wrapper `9.9.4`** / **Android Gradle Plugin `9.5.3`**
- **Android SDK** with `compileSdk 37`

### Build Commands

```bash
# Build Debug APK
./gradlew assembleDebug

# Install Debug APK on a connected Android device
./gradlew installDebug

# Build Release APK (unsigned unless RELEASE_* signing variables are configured)
./gradlew assembleRelease

# Run unit test tasks and Android Lint
./gradlew test lintDebug
```

Build outputs are generated at:

- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

For signed release builds, provide `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD` as Gradle properties or environment variables.

---

## Documentation, Privacy & License

- [Privacy Policy](docs/PRIVACY%20POLICY.md)
- [Contributing Guide](docs/CONTRIBUTING.md)
- **License**: Open Source under the [Creative Commons Attribution 4.0 International License (CC BY 4.0)](LICENSE).

## Acknowledgments

- Created and maintained as **URL Shield** by **VnjVibhash** (`Amit Sarakar & Vivek Kumar`).
- Upstream core architecture and modules from [TrianguloY/URLCheck](https://github.com/TrianguloY/URLCheck) and contributors (`PabloOQ`, `anoop-b`, `coderj001`).
- Built-in rule definitions and integrations powered by [ClearURLs](https://rules2.clearurls.xyz/), [StevenBlack/hosts](https://github.com/StevenBlack/hosts), VirusTotal v3 API, and Unshorten.me.
