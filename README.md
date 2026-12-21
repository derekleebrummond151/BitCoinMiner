# Hashline

A responsive Bitcoin mining and portfolio dashboard for monitoring a mining fleet,
wallet balance, estimated earnings, and live BTC market data.

## Run locally

From the repository root:

```bash
python3 -m http.server 4173
```

Open `http://localhost:4173`.

The dashboard loads live Bitcoin price data from CoinGecko and falls back to sample
values if the API is unavailable. Mining hashrates and wallet balances are simulated
and do not represent real mining rewards or a connected wallet.

## Install as an app

The web dashboard is an installable Progressive Web App. Serve it over HTTPS (or
localhost during development), open it in a supported browser, and choose **Install
app**. On iPhone or iPad, open the site in Safari, tap **Share**, then **Add to Home
Screen**. The dashboard shell stays available offline after its first successful load;
live Bitcoin prices require an internet connection.

## Native Android app

The native Kotlin implementation lives in [`android/`](./android). Open that directory
as a Gradle project in Android Studio, then run the `app` configuration on an Android
device or emulator. To build a debug APK from a shell, run:

```bash
cd android
./gradlew assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`. GitHub
Actions also builds it on pushes and uploads it as the `hashline-debug-apk` artifact.