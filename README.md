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

## Build the Android APK

The Android project is generated from the web app during the GitHub Actions build.
Pushes to `main`, pull requests targeting `main`, and manual workflow runs build a
debug APK. Download `BitcoinMiner-Android-APK` from the workflow run's artifacts.
