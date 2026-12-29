# Changelog

## 1.0.0-beta.3

- Breaking: UxTracker is now called Cluphy. The library is `cluphy-android-sdk`, the package `com.wzagroup.cluphy`, and the
  classes `Cluphy` and `CluphyConfig`.
- Create a new write key in the console: keys now start with `clu_pk_`.
- What an earlier version left on the phone is not read, so each installation counts as new once.
- Events are sent as soon as the app opens. Before, they could wait up to `flushIntervalSeconds`.

## 1.0.0-beta.2

- Events stay on the phone until UxTracker confirms them. Before, they were deleted when something else answered, like a
  proxy or a wrong `serverUrl`.
- `optOutByDefault` stores nothing until `optIn()`: `distinctId()` is null, and the installation and the open app are
  recorded when the person accepts. Before, that installation was never counted.
- `optOut()` and `optIn()` take effect at once, also for `isOptedOut()`, `identify()` and `register()`.
- A clock that goes back starts another session, instead of keeping the same one until it catches up.
- Properties can be `Uri`, `URL`, `URI`, `UUID`, `FloatArray` and the dates of `java.time` (from Android 8).
- Events and screens with a blank name are ignored, and so are the SDK's own names, like `$screen`, in `track()`.
- `locale` no longer includes the preferences of Android 14, such as the first day of the week.

## 1.0.0-beta.1

- New SDK: events on disk, batches, retries, sessions, users, groups and consent.
- Breaking: replaces the API of 0.0.x.
