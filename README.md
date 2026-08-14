# hush

A calm, text-first Android launcher. No app icons, no widgets, no folders,
no wallpaper clutter — just typography on a plain background.

## Why

Phones are engineered to be opened. hush is engineered to be closed.

- **Your favorites, as words.** A clock and up to eight apps as plain text.
- **No app drawer.** Every other app is reached by typing its name. If you
  can't name what you want, you probably don't want it.
- **A pause before the feed.** Mark apps as distracting and hush makes you
  breathe through a short countdown before they open — or lets you change
  your mind.
- **Honest screen time.** Today's total, quietly, at the bottom of home.

## Privacy

hush has **no internet permission**. It cannot phone home, sync, track, or
show ads — the operating system forbids it. Screen time is computed on
device from Android's usage statistics and never leaves your phone. The
usage-access permission is optional; decline it and hush simply doesn't
show screen time.

## Install

- F-Droid: coming soon
- GitHub Releases: download the APK from the latest release

## Build

Requires JDK 17 and the Android SDK.

    ./gradlew assembleDebug

## Contributing

Issues and PRs welcome. Keep it calm: features that add noise, engagement,
or decoration are out of scope — see `docs/superpowers/specs/` for the
design intent.

## License

MIT
