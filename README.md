# Re:ANIME Premium — Android starter project

A Kotlin/Jetpack Compose Android application shell for Re:ANIME, configured for phones, tablets, and Android TV. The site is loaded at `https://reanime.cz/home` in Android WebView so the site's own account, navigation, and third-party embedded player remain responsible for playback.

## Build an APK without Android Studio (VS Code + GitHub)

This repository includes `.github/workflows/build-apk.yml`. GitHub's cloud runner installs JDK 17, Android SDK Platform 35, and Gradle 8.9, then builds a debug APK.

1. Extract `ReAnimePremium-Android-Project.zip` on your computer.
2. Create a new repository on GitHub (for example, `ReAnimePremium`).
3. In VS Code, open the extracted **ReAnimePremium** folder.
4. Open VS Code's terminal and run:
   ```bash
   git init
   git add .
   git commit -m "Initial ReAnime Premium Android project"
   git branch -M main
   git remote add origin https://github.com/YOUR-USERNAME/ReAnimePremium.git
   git push -u origin main
   ```
   Replace `YOUR-USERNAME` with your GitHub username. If Git asks you to sign in, complete the browser sign-in.
5. On GitHub, open the repository's **Actions** tab. Select **Build Re:ANIME Premium APK**, choose **Run workflow**, and run it on `main`.
6. When the run finishes successfully, open it and download the artifact named **ReAnimePremium-debug-apk**. Extract it; the installable file is `app-debug.apk`.
7. Transfer the APK to your Android device and install it. Android may ask you to allow installation from that file manager/browser.

A push to `main` or `master` also starts a build automatically. The workflow artifact is retained for 14 days.

## Current implementation
- Responsive compact layout for phones and wide layout for tablets / TVs.
- Android TV launcher category and touchscreen-optional manifest features.
- Focusable Compose navigation with visible focus styling for remote control.
- WebView with JavaScript, DOM storage, and media playback settings enabled.
- Site navigation attempts to activate the matching visible site control instead of assuming undocumented URL routes.
- Back navigation follows WebView history.

## Playback notes
Re:ANIME's public homepage says it links to media hosted by third-party services rather than storing video files itself. This starter therefore keeps playback in the site's original embedded player. A separate Media3 player should only be added after confirming that a particular stream is directly accessible in a supported format and that the provider permits external playback. This project does not extract protected streams, bypass DRM, or circumvent access restrictions.

## Before publishing
- Confirm Re:ANIME's terms permit this third-party client / WebView use.
- Test sign-in, search, schedule, subtitles, fullscreen, orientation changes, and playback on the target TV and tablet models.
- Review cookies, privacy disclosures, app icon, signing key, and target SDK requirements.
- This is a debug APK build workflow; a production release should use a securely stored signing key and a release build configuration.
