# Gree AC Remote (Android)

A small open-source Android infrared remote for Gree air conditioners. Controls: power, temperature (16–30 °C), mode, fan, vertical swing, turbo, sleep and display light. Two remote profiles are available: YAW1F and YBOFB.

## Requirements

- Android 6.0 or later and a **built-in infrared transmitter** that supports 38 kHz.
- A compatible Gree indoor unit. Check the original remote's model before trying either profile.
- The app cannot control a Wi-Fi-only AC; it does not connect to Gree cloud services.

## Download

After this repository is made public and a `v*` tag is pushed, download `app-debug.apk` from the [latest release](../../releases/latest). Android may ask you to allow installation from your browser. Releases use Android's **development signing key**, so a later APK from another build may not update an earlier installation without uninstalling it first.

## Build

Open in Android Studio with JDK 17 and Android SDK 35; build the `app` module. Or use Android SDK and Gradle 8.11.1 (Gradle 8.11.1 requires JDK 17):

```bash
gradle :app:assembleDebug
bash scripts/test-protocol.sh
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. The GitHub Actions workflow runs the protocol checks, builds a debug APK and uploads it as a workflow artefact. A version tag such as `v1.0.0` creates a public GitHub Release with an APK when the repository is public.

## Usage

Point the IR end of the phone at the AC. Select the remote profile matching your original remote and press Power. The app reports unsupported IR hardware rather than pretending to transmit. The display reflects **the last settings requested from the phone**: infrared offers no read-back from the unit. Keep the original remote for unsupported functions.

## Scope and compatibility

This implementation targets the 64-bit Gree family used by several remotes. Gree has other protocol variants, and some models interpret features differently. A successful protocol test proves the bytes and timings produced by the code, **not physical compatibility** with your particular AC. No physical AC test or signed production release is claimed. Further details: [docs/PROTOCOL.md](docs/PROTOCOL.md).

Not affiliated with or endorsed by Gree Electric Appliances. Licensed under [MIT](LICENSE).
