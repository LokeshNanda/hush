# Manual test checklist

Run before each release, ideally on API 26, 29, and 34+ emulators.

## Launcher basics
- [ ] Fresh install → onboarding → set as default via role dialog (29+) or
      home settings (26–28)
- [ ] HOME press from another app returns to hush home
- [ ] Back on home does nothing (no flash, no exit)
- [ ] `adb shell am kill dev.hush.launcher` then HOME → cold start < ~500ms,
      correct favorites
- [ ] Dark/light system toggle on every screen (app is portrait-locked by design — verify no rotation occurs)

## Apps
- [ ] Install an app while on Search → appears in results live
- [ ] Uninstall a favorite → disappears from home without crash
- [ ] App with two launcher activities shows both, each launches correctly

## Search
- [ ] Swipe up → keyboard already open
- [ ] Two letters filter correctly; IME Go launches the top hit
- [ ] Re-entering search starts blank

## Pause
- [ ] Distracting app counts down and opens at 0
- [ ] "i'll skip it" returns home, app does not open
- [ ] HOME mid-countdown → app does not open (also after returning)
- [ ] Changing system clock mid-countdown does not shorten it
- [ ] Uninstall the paused app mid-countdown → returns home

## Screen time
- [ ] Grant usage access → line appears within a minute
- [ ] Revoke mid-session → hint returns, no crash
- [ ] Long-press hint → dismissed forever

## Accessibility
- [ ] TalkBack: clock, favorites, screen-time line, search results all
      announced sensibly
