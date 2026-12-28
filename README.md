# UxTracker Android SDK

Native Android SDK for UxTracker product analytics. Events are stored on disk, sent in order, retried with backoff, and
never block or crash your app.

- **Android** 5 and later (API 21) · **Kotlin** 2.0 and later, or Java · **Dependencies:** only Kotlin's standard library

## Install

With [JitPack](https://jitpack.io), in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

and in your app module:

```kotlin
dependencies {
    implementation("com.github.JorgeLuisZB:uxtracker-android-sdk:1.0.0-beta.2")
}
```

## Use

Initialize once, in `Application.onCreate`:

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        UxTracker.initialize(
            this,
            UxTrackerConfig.Builder(
                writeKey = "uxt_pk_live_mx_…",                   // project write key
                serverUrl = "https://uxtracker.example.com/mx",  // your project's region
            )
                .debug(BuildConfig.DEBUG)
                .build(),
        )
    }
}
```

Then anywhere:

```kotlin
UxTracker.track("Order completed", mapOf("order_number" to 1234, "total" to 598.5))
UxTracker.screen("Cart")

UxTracker.identify("user_98231", mapOf("plan" to "premium"))         // on login; never an email or phone
UxTracker.group("company", "company_417", mapOf("name" to "Acme"))
UxTracker.unsetGroup("company")
UxTracker.register(mapOf("app_theme" to "dark"))                     // added to every later event
UxTracker.unregister("app_theme")

UxTracker.reset()                                                    // on logout
UxTracker.flush()                                                    // send now (normally automatic)
UxTracker.distinctId()                                               // user or anonymous id
```

Java works the same way: `UxTracker.track("Order completed", properties);`.

## Consent

```kotlin
UxTracker.optOut()       // stops recording and deletes what wasn't sent
UxTracker.optIn()        // records again
UxTracker.isOptedOut()
```

Both are remembered. If your app has to ask first, turn on `optOutByDefault`: nothing is stored or sent until `optIn()`,
and the installation counts from that moment. What was called before is lost, so call `identify`, `group` and `register`
after it.

## Configuration

| Builder method | Default | |
|---|---|---|
| `flushIntervalSeconds` | 30 | Automatic send interval (min 5) |
| `flushAt` | 20 | Send when this many events are queued (1–100) |
| `maxQueueSize` | 10,000 | Oldest events are dropped beyond it |
| `sessionTimeoutSeconds` | 1,800 | Time in background that starts a new session |
| `trackAppLifecycle` | true | `$app_installed`, `$app_updated`, `$app_opened`, `$app_backgrounded` |
| `optOutByDefault` | false | Store and send nothing until `optIn()`, for apps that ask first |
| `debug` | false | Verbose `UxTracker` logs; allows `http://` servers |

## What it collects

`context.library`, `app` (name, version, build, package), `device` (manufacturer, model, type), `os`, `screen`,
`locale`, `timezone`, and `network` only if your app already holds `ACCESS_NETWORK_STATE`. It never collects
advertising ids, Android ID, IP addresses, location or contacts, and never requests permissions.

### Google Play's Data safety form

Google asks you to declare what the SDKs of your app collect. This is what UxTracker adds:

| Data type | Why |
|---|---|
| **App interactions** (App activity) | The events and screens you record |
| **Device or other IDs** | A random id for each installation |
| **User IDs** (Personal info) | Only if you call `identify` |

- All of it is **collected**, for the **Analytics** purpose, and isn't processed ephemerally. Google doesn't call it
  sharing when a service provider processes it on your behalf.
- It is **encrypted in transit**: the SDK only sends to `https://` addresses, except with `debug`.
- It is **optional** only if everyone can say no in your app, with `optOut()` or `optOutByDefault`.
- Owners and admins of your organization can delete a person's data in UxTracker, if someone asks you to.
- Add what you send yourself: a name or an email in `identify`, for example, are other data types.

## Behaviour

- Events are written to a SQLite queue on a background thread and sent gzipped in batches of up to 100.
- Sending happens every `flushIntervalSeconds`, when `flushAt` events are queued, and when the app goes to
  the background.
- Server errors and network failures retry with exponential backoff (up to 5 minutes); `429` waits for
  `Retry-After`; an invalid key stops sending until the next launch without deleting events.
- Events leave the queue only when UxTracker itself answers that it received or refused them. Any other answer, such
  as a wrong `serverUrl`, a proxy or a Wi-Fi sign-in page, keeps them, logs an error and is retried with the same backoff.
- Invalid properties (unsupported types, NaN, keys starting with `$`, nesting deeper than 3) are dropped with a
  warning; strings over 8,192 characters are truncated. Dates are sent as ISO 8601 text in UTC, and `Uri`, `URL` and
  `UUID` as text too.
- Names of events have up to 200 characters. Empty ones and those starting with `$` are ignored with a warning.

## For wrapper SDKs

An SDK that wraps this one, like the Flutter SDK, calls `UxTracker.setWrapper("uxtracker-flutter", version)` before
`initialize`, so events report the wrapper as `context.library` with this SDK as `library.core`.

## Development

```bash
./gradlew :uxtracker:testDebugUnitTest          # JVM + Robolectric tests
UXTRACKER_E2E_SERVER_URL=http://localhost:9001 UXTRACKER_E2E_WRITE_KEY=uxt_pk_test_mx_… \
  ./gradlew :uxtracker:testDebugUnitTest --tests '*LiveBackendTest*'   # against a running backend
```

Releases: write the changes in `CHANGELOG.md`, change `uxtrackerVersion` in `gradle.properties`, tag it (e.g.
`1.0.0-beta.2`) and JitPack builds it.
