<div align="center">

# Loops AI Chat SDK — Android Example

**AURA — a Kotlin + Jetpack Compose demo storefront that hosts the Loops AI Chat SDK end to end**

[![Android](https://img.shields.io/badge/Android-minSdk%2024%20%C2%B7%20compileSdk%2035-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)](https://developer.android.com/jetpack/compose)
[![JDK](https://img.shields.io/badge/JDK-17-ED8B00?logo=openjdk&logoColor=white)](https://adoptium.net)
[![Chat SDK](https://img.shields.io/badge/Chat%20SDK-1.0.4-1F6FEB)](https://github.com/loopsmartai/loopsai-sdk-android)
[![Docs](https://img.shields.io/badge/Docs-loopsai.com-6E56CF)](https://test-docs.loopsai.com/docs/integrations/sdks/android)

**[English](./README.md)** · [Türkçe](./README.tr.md)

</div>

A Jetpack Compose demo storefront called **AURA** that hosts the Loops AI Chat SDK end to end: browse
a product catalog, open a product detail page, run Virtual Try-On and Find My Size against the live
agent, escalate a local search to AI search, check out a demo bag, and watch every analytics event
the SDK emits land in a built-in inspector. It is a complete, runnable reference host —
`chat/ChatSheetFragment.kt` is the one file to read if you only read one.

<details>
<summary><strong>Contents</strong></summary>

- [Prerequisites](#prerequisites)
- [Get your credentials](#get-your-credentials)
- [Setup](#setup)
- [Configuration file](#configuration-file)
- [Register your products](#register-your-products)
- [What this example demonstrates](#what-this-example-demonstrates)
- [Presenting the chat](#presenting-the-chat)
  - [What the bottom sheet does](#what-the-bottom-sheet-does)
  - [Close overlays when you dismiss the chat](#close-overlays-when-you-dismiss-the-chat)
  - [Window insets are the host app's job](#window-insets-are-the-host-apps-job)
- [SDK dependency](#sdk-dependency)
- [Google Analytics (optional)](#google-analytics-optional)
  - [How events flow](#how-events-flow)
  - [What you must supply](#what-you-must-supply)
- [Notes for shipping your own build](#notes-for-shipping-your-own-build)

</details>

---

## Prerequisites

| Requirement | Details |
| :-- | :-- |
| JDK | 17 |
| Android Studio | **Ladybug (2024.2.1) or newer.** This project is on Android Gradle Plugin 8.7.3 / Gradle 8.10.2; an older Studio rejects it at sync with "The project is using an incompatible version of the Android Gradle plugin" and offers a downgrade that then breaks the build. |
| Android SDK | `compileSdk 35` installed |
| Device or emulator | API 24 (`minSdk 24`) or newer |
| Loops AI agent id | See [Get your credentials](#get-your-credentials) below |

---

## Get your credentials

- **Agent id** — sign in at [platform.loopsai.com](https://platform.loopsai.com/sign-in) (or
  [sign up](https://platform.loopsai.com/sign-up)) and copy the agent id from the Configurator. See
  [Get an agent id](../README.md#get-an-agent-id) for the full walkthrough. This is the only value
  the SDK requires; the organization, enabled flows, and theme all resolve server-side from the
  agent id.
- **A Firebase project** — optional, and only if you want the example to forward analytics to GA4.
  The app builds and runs without one.

The only value you fill in by hand is `loops.agentId` in `loops.properties`, the configuration file
you create by copying `loops.properties.template`. A `.template` file is meant to be copied and
filled in. `.sample` works differently: the `YOUR_` tokens in `app/google-services.json.sample` are a
shape reference only — you replace that whole file with the one Firebase generates, you never edit
it.

---

## Setup

1. Open `android-chat-example/` in Android Studio. Android Studio generates `local.properties` on
   first open; it is git-ignored and must stay untracked. `loops.properties` is a separate,
   dedicated file that you create yourself — Android Studio never generates or rewrites it.

2. Copy the configuration template at the example root and fill in your agent id:

   ```bash
   cp loops.properties.template loops.properties
   ```

   ```properties
   loops.agentId=YOUR_AGENT_ID
   ```

3. Sync Gradle and run the `app` configuration.

   > **First sync note.** The SDK artifact `com.github.loopsmartai:loopsai-sdk-android:1.0.4` is
   > served by JitPack, which builds the artifact the first time it is requested. If the first sync
   > fails with `Could not find com.github.loopsmartai:loopsai-sdk-android:1.0.4`, wait a minute and
   > sync again.

---

## Configuration file

`loops.properties` lives at the example root, next to `settings.gradle.kts`. `app/build.gradle.kts`
reads it at Gradle configuration time and surfaces the values as `BuildConfig` string fields, which
`app/src/main/kotlin/com/loopsai/chatexample/chat/LoopsConfig.kt` reads — that object stays the
single place the app gets its Loops AI configuration from.

| Key | Meaning |
| :-- | :-- |
| `loops.agentId` | Your Loops AI agent id, from the Configurator. |
| `loops.chatHostUrl` | Leave blank to use the hosted production chat host. Set an `http://` or `https://` URL to point the SDK at an on-premise host instead. |

- **Profile → Environment** shows the two targets as chips, plus the host the selected one resolves
  to: `Production` is `chat.loopsai.com`, and `Custom host` is whatever `loops.chatHostUrl` holds
  (`—` when it is blank). The app preselects `Custom host` when a valid URL is present and
  `Production` otherwise; you can switch between them at runtime and the next chat launch uses the
  new target.
- The file is git-ignored and must never be committed. Only `loops.properties.template` is tracked,
  and it holds placeholders only.
- **The app builds and runs without the file.** A fresh clone has only the template. A missing file,
  a missing key, or an empty value degrades to the placeholder agent id `YOUR_AGENT_ID` and the
  production host — never a Gradle sync failure and never a crash. A `loops.chatHostUrl` that is not
  an `http://` or `https://` URL is treated as unset, so a stray placeholder there cannot select a
  broken host. See [Running without an agent id](../README.md#running-without-an-agent-id) for
  exactly what works and what does not in that state.
- The values are compiled into `BuildConfig`, so **sync Gradle and rebuild after editing
  `loops.properties`**; the app does not re-read the file at runtime.

---

## Register your products

**Required for the AI actions to return results.** Virtual Try-On, Find My Size, and AI product
search only resolve for product codes that are registered for your agent. The bundled catalog
(`app/src/main/assets/catalog/catalog.json` — 56 fictional AURA items priced in TRY, with a matching
image per code under `catalog/images/`) is **display-only** until you either register those codes for
your agent or swap in your own catalog JSON plus images.

The exact map the SDK expects is `sdkProductContext` in
`app/src/main/kotlin/com/loopsai/chatexample/model/Product.kt`:

```kotlin
mapOf(
    "productCode" to code,
    "productName" to name,
    "category" to category.raw,
    "price" to price.toInt().toString(),
    "currency" to currency,
    "image" to baseImageUrl
)
```

`productCode` is the key that must match a product registered for your agent.

> ⚠️ **`image` must be a publicly reachable absolute `https://` URL in your own app.** The bundled
> demo catalog stores `baseImageUrl` as an on-device asset path (`/catalog/images/<code>.jpg`), which
> is fine for rendering the local storefront but is not fetchable server-side, so the assistant's
> quoted-product card renders without an image. When you swap in your own catalog, put a real hosted
> URL in `baseImageUrl` — or drop the `image` key entirely if you have none.

---

## What this example demonstrates

| App action | SDK call |
| :-- | :-- |
| Ask AI (FAB / Profile) | `LoopsAIChat.newFragment(config, listener)` |
| Virtual Try-On (PDP) | `fragment.startVirtualTryOn(product)` |
| Find My Size (PDP) | `fragment.suggestSize()` |
| Product context | `fragment.updateContext(...)` on `onReady` |
| AI search (Search tab) | `fragment.openWithSearch(query, productsOnly = true)` with a fresh conversation |
| Ask about this product (PDP) | `fragment.quoteProduct(productContext)` |
| Product link tapped in chat | `LoopsAIChatListener.onOpenUrlRequested` → own product screen for catalog links, otherwise the SDK default (external browser) |
| SDK analytics in | `LoopsAIChatListener.onAnalyticsEvent` → in-app log + GA4 |
| Host analytics out | `add_to_cart` / `begin_checkout` / `purchase` built in the same canonical envelope |
| Reset | `LoopsAIChat.resetAllData(context)` |

The rest of the app is an ordinary Compose storefront — Shop, product detail, Search, Bag, Profile —
plus a captured-events screen and a debug overlay so you can see the event stream without a network
proxy.

---

## Presenting the chat

The SDK hands you a `LoopsAIChatFragment`; **how** you present it is the host app's call. This
example ships both patterns, and routes every entry point — the FAB, AI search, and the three
product-detail AI actions — through the single `launchChat(...)` in `chat/ChatLauncher.kt`, so the
storefront never knows which one is in use.

| Presentation | Host | Notes |
| :-- | :-- | :-- |
| Bottom sheet | `chat/ChatSheetFragment.kt`, a Material 3 `BottomSheetDialogFragment` | **Recommended default.** The Android counterpart of the iOS example's `.sheet` with a `.large` detent. |
| Full screen | `chat/ChatActivity.kt`, a plain `AppCompatActivity` | Alternative, kept in the codebase as a reference. Reach for it when the chat is a destination rather than an overlay. |

Switching is one constant at the top of `chat/ChatLauncher.kt`, which ships as the bottom sheet:

```kotlin
val CHAT_PRESENTATION = ChatPresentation.BOTTOM_SHEET
```

Set it to `ChatPresentation.FULL_SCREEN` to present `ChatActivity` instead.

Both hosts do the same four things: build the `LoopsAIChatConfig` from app state, commit the
fragment, re-apply the product and user context on `onReady`, and fire exactly one deep action per
presentation. `chat/ChatArgs.kt` is the shared plumbing that carries a `ChatIntent` — with its
product context, query, and `startFresh` flag — into either host as a `Bundle` and replays it against
the fragment. **The ordering is load-bearing:** `suggestSize()`, `startVirtualTryOn(...)` and
`sendMessage(...)` are silently dropped before the web runtime reports `ready`, which is why the
action fires from `onReady` behind a one-shot flag instead of straight after the fragment
transaction. Get that wrong and Find My Size / Virtual Try-On / AI search open an empty chat.

### What the bottom sheet does

- Opens **expanded and full height**: `onStart` sets the sheet view's height to `MATCH_PARENT`, then
  `skipCollapsed = true` and `STATE_EXPANDED`, so a partial drag can never leave a half-height chat.
- **Owns its own top bar.** `res/layout/fragment_chat_sheet.xml` puts a drag handle and a trailing
  close button above the chat, and the config passes `showCloseButton = false` so the SDK does not
  draw a second one. That pairing is the point: when the host supplies the close control, disable the
  SDK's, or the close affordance ends up split across two surfaces. The iOS example does the same
  thing in `Views/Chat/ChatPresenter.swift`.
- Marks the chat area with `android:nestedScrollingEnabled="true"`, which makes
  `BottomSheetBehavior` treat it as scrolling content and leave its vertical gestures alone. Without
  that flag the behavior swallows every swipe over the WebView and the transcript cannot scroll.
- Is dismissed through the chat's own close button and the system back gesture rather than a drag
  handle.
- The SDK's own close button keeps working: `onCloseRequested` closes any open overlay, then calls
  `dismiss()`.
- The analytics debug overlay renders on top of the chat inside the sheet, below the drag handle.
- The sheet needs Material Components, so `com.google.android.material` is a dependency
  (`gradle/libs.versions.toml` → `implementation(libs.material)`) and `res/values/themes.xml`
  declares `Theme.ChatExample.ChatSheet`. The SDK itself does not require Material — this is a
  presentation choice.

### Close overlays when you dismiss the chat

`LoopsAIChatConfig.keepAliveEnabled` defaults to `true`, so the chat WebView is pooled: dismissing
the chat does **not** reload the web runtime, which is what makes the next open instant. The flip
side is that the runtime's in-memory state survives — including a full-screen overlay the user left
open, such as Find My Size or Virtual Try-On. Reopen the chat and you land on that overlay instead of
the conversation.

So a host app should ask the runtime to close its overlays on the way out, while the SDK fragment is
still attached. Both hosts call `fragment.closeOverlays()`:

- **Sheet** — from `onDismiss(...)`, ahead of `super.onDismiss(...)`, which covers drag-to-dismiss,
  the system back gesture and a tap outside the sheet; plus directly in `onCloseRequested` for the
  SDK's own close callback.
- **Activity** — from `finish()`, ahead of `super.finish()`. Every dismissal funnels through it,
  including the back gesture and `onCloseRequested`.

**The ordering matters:** once the fragment is detached the call is a silent no-op and the stale
overlay returns on the next open. Do not reach for `keepAliveEnabled = false` here — the goal is to
reset overlay state, not to give up the warm runtime.

### Window insets are the host app's job

The SDK fills the container you hand it; it does not inset itself. On `compileSdk 35` (Android 15)
your app is edge-to-edge whether it asks for it or not, so a container that ignores insets draws the
chat **underneath the status bar**. Both hosts handle it, each in the idiomatic way for its shape:

- **Sheet** — `Theme.ChatExample.ChatSheet` inherits `Theme.Material3.Light.BottomSheetDialog`, which
  leaves Material's edge-to-edge mode off, so `BottomSheetDialog` keeps `fitsSystemWindows` on its
  own root and the sheet is laid out inside the system bars. Starting below the status bar is the
  whole point of a sheet. That same theme sets `android:windowSoftInputMode="adjustResize"`, so the
  keyboard shrinks the sheet instead of covering the chat input.
- **Activity** — `ChatActivity` calls `enableEdgeToEdge()` (the way `MainActivity` already does) and
  pads the container that hosts the fragment from a `ViewCompat.setOnApplyWindowInsetsListener`,
  reading `systemBars() or ime()` so one padding pass covers the status bar, the navigation bar, and
  the keyboard.

Do one of the two in your own host. Nothing in the SDK will do it for you.

---

## SDK dependency

Two pieces of wiring are all you need to copy into your own app.

**`settings.gradle.kts`** — add JitPack inside `dependencyResolutionManagement.repositories`. It must
go here and not in `app/build.gradle.kts`: this project sets
`RepositoriesMode.FAIL_ON_PROJECT_REPOS`, which makes Gradle reject any module-level
`repositories { }` block.

```kotlin
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://jitpack.io")
            content { includeGroup("com.github.loopsmartai") }
        }
    }
}
```

**`gradle/libs.versions.toml`** — the coordinate itself.

```toml
[versions]
loopsaiChat = "1.0.4"

[libraries]
loopsai-chat = { group = "com.github.loopsmartai", name = "loopsai-sdk-android", version.ref = "loopsaiChat" }
```

Then `implementation(libs.loopsai.chat)` in `app/build.gradle.kts`.

---

## Google Analytics (optional)

This example ships a reference Firebase Analytics forwarding path so you can see how the SDK's
canonical analytics events map to GA4 `logEvent` calls. No real Firebase project is bundled — you
supply your own, or skip this section entirely.

### How events flow

1. The SDK surfaces every canonical event to the host via
   `LoopsAIChatListener.onAnalyticsEvent(fragment, event)` (wired in both
   `chat/ChatSheetFragment.kt` and `chat/ChatActivity.kt`). The app's own commerce events
   (`add_to_cart`, `begin_checkout`, `purchase`) are emitted from `data/AppState.kt` in the same
   canonical envelope.
2. Both paths call `GoogleAnalyticsForwarder`
   (`app/src/main/kotlin/com/loopsai/chatexample/analytics/GoogleAnalyticsForwarder.kt`), which maps
   the canonical payload to a GA4 `Bundle` and calls `FirebaseAnalytics.logEvent(...)`.
   `ecommerce.items` maps to `FirebaseAnalytics.Param.ITEMS`; only string and number fields are
   forwarded, because GA4 rejects nested values.

### What you must supply

1. Create a Firebase project and register an **Android** app whose package name matches this
   project's `applicationId` — `com.loopsai.chatexample`, unless you change it in
   `app/build.gradle.kts`.
2. Download the real `google-services.json` and drop it into `app/`. Use
   `app/google-services.json.sample` only as a shape reference; the real file is git-ignored and must
   never be committed.
3. Nothing else. The `com.google.gms.google-services` plugin is applied **only when
   `app/google-services.json` exists**, so the app builds and runs fine without Firebase —
   `GoogleAnalyticsForwarder` sees no initialized `FirebaseApp` and no-ops.

---

## Notes for shipping your own build

- Change `applicationId` in `app/build.gradle.kts` before publishing, and regenerate
  `google-services.json` so its `package_name` matches. This example deliberately keeps
  `com.loopsai.chatexample` so the bundled sample config lines up out of the box.
- Provide your own release signing config and R8/ProGuard rules — this example ships neither, and
  `release` has `isMinifyEnabled = false`.
- No launcher icon ships with this example: `<application>` sets no `android:icon`, so the app
  installs with the stock Android icon. Add your own `mipmap` resources before publishing.
- The EN/TR chips in the Profile tab drive the SDK's `locale` parameter only. The host UI here is
  English-only — `app/src/main/res` carries no localized strings — so the storefront chrome does not
  change when you flip the toggle. The iOS example does localize its own UI.
- The catalog is priced in TRY. Change `catalog.json` and the `"TRY"` fallbacks in
  `data/AppState.kt` if you need another currency.
