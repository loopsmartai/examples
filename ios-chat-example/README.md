<div align="center">

# Loops AI Chat SDK — iOS Example

**AURA — a Swift + SwiftUI demo storefront that hosts the Loops AI Chat SDK end to end**

[![iOS](https://img.shields.io/badge/iOS-26.0%2B-000000?logo=apple&logoColor=white)](https://developer.apple.com/ios/)
[![Swift](https://img.shields.io/badge/Swift-SwiftUI-F05138?logo=swift&logoColor=white)](https://developer.apple.com/xcode/swiftui/)
[![Xcode](https://img.shields.io/badge/Xcode-26.4%2B-147EFB?logo=xcode&logoColor=white)](https://developer.apple.com/xcode/)
[![Chat SDK](https://img.shields.io/badge/Chat%20SDK-1.0.2-1F6FEB)](https://github.com/loopsmartai/loopsai-sdk-ios)
[![Docs](https://img.shields.io/badge/Docs-loopsai.com-6E56CF)](https://test-docs.loopsai.com/docs/integrations/sdks/ios)

**[English](./README.md)** · [Türkçe](./README.tr.md)

</div>

A SwiftUI demo storefront ("AURA") that hosts the Loops AI Chat SDK end to end: browse a catalog,
open a product page, and drive virtual try-on, size guidance, product Q&A and AI product search
through the SDK — plus a live panel showing every analytics event the SDK emits.

The only value you fill in by hand is `AGENT_ID` in your own copy of `LoopsConfig.plist.template` —
see [Configuration file](#configuration-file). No Swift source edit is needed. The `YOUR_` tokens in
`GoogleService-Info.plist.sample` are a shape reference only — you replace that whole file with the
one Firebase generates, you never edit it.

<details>
<summary><strong>Contents</strong></summary>

- [Prerequisites — READ FIRST](#prerequisites--read-first)
- [Setup](#setup)
- [Configuration file](#configuration-file)
- [Register your products](#register-your-products)
- [What this example demonstrates](#what-this-example-demonstrates)
  - [Close overlays when you dismiss the chat](#close-overlays-when-you-dismiss-the-chat)
- [Adding the SDK to your own app](#adding-the-sdk-to-your-own-app)
- [Google Analytics (optional)](#google-analytics-optional)
  - [How events flow](#how-events-flow)
  - [What you must supply](#what-you-must-supply)
- [Notes](#notes)

</details>

---

## Prerequisites — READ FIRST

**This project requires Xcode 26.4 or newer and runs on iOS 26.0+.**

It will not open or compile on an older Xcode. This is not negotiable and it is not a bug:

- The project file is `objectVersion 77`, which older Xcode versions cannot read.
- The app uses iOS 26-only APIs: `.glassEffect` in `Chat Example/Views/Components/ChatFAB.swift` and
  `Chat Example/Views/Debug/AnalyticsOverlayView.swift`, and the `Tab(_:systemImage:)` builder in
  `Chat Example/Views/RootTabView.swift`.
- `IPHONEOS_DEPLOYMENT_TARGET` is `26.0`.

**The iOS 26 floor comes from this sample app, not from the SDK.** The Loops AI Chat SDK itself
supports iOS 15 and later. If you are integrating into an app with a lower deployment target, read
this example for the wiring and ignore its iOS 26 UI chrome.

You also need:

| Requirement | Details |
| :-- | :-- |
| Apple Developer account | A free personal team is enough to install on a device — the example ships with no provisioned capabilities. A paid team is needed only if you opt into Universal Links (step 5) or distribute the app. |
| Loops AI agent id | Sign in at [platform.loopsai.com](https://platform.loopsai.com/sign-in) (or [sign up](https://platform.loopsai.com/sign-up)) and copy it from the Configurator. See [Get an agent id](../README.md#get-an-agent-id) for the full walkthrough. |

---

## Setup

1. **Open the project.**

   ```sh
   open "ios-chat-example/Chat Example.xcodeproj"
   ```

   Quote the path — the directory name contains a space. On first open Xcode resolves two remote
   Swift packages:

   - `loopsai-sdk-ios`, pinned to `1.0.2` (Up to Next Major Version)
   - `firebase-ios-sdk`, 11.x

   No local checkout of anything is needed. Both are pinned in
   `Chat Example.xcodeproj/project.xcworkspace/xcshareddata/swiftpm/Package.resolved`.

2. **Select your signing team.** Target `Loops AI Showcase` → Signing & Capabilities → Team.
   `DEVELOPMENT_TEAM` ships **empty** in Debug and Release, at both project and target level, so
   nothing is pre-bound to someone else's Apple Developer account.

3. **Change the bundle identifier.** Replace `PRODUCT_BUNDLE_IDENTIFIER`
   (`com.example.loopsaichatexample`) with your own reverse-DNS identifier in **both** Debug and
   Release. Apple bundle ids are globally unique across developer teams, so automatic signing fails
   until you do this.

4. **Set your agent id.** Copy the committed template into the app folder and fill in `AGENT_ID`
   with the agent id from the [Loops AI dashboard](https://platform.loopsai.com/sign-in)
   Configurator:

   ```sh
   cd ios-chat-example
   cp LoopsConfig.plist.template "Chat Example/LoopsConfig.plist"
   ```

   Then open `Chat Example/LoopsConfig.plist` and replace `YOUR_AGENT_ID` with your own. Leave the
   other keys empty unless you need them.

   No Xcode project change is required. `Chat Example/` is a synchronized folder group, so Xcode
   picks the new file up as an app resource on its own — exactly like `GoogleService-Info.plist`.
   Your copy is git-ignored.

   That single value is all the SDK needs — the organization, the enabled flows (try-on, sizing,
   search) and the chat theme all resolve server-side from it.

5. **Universal Links — opt-in, off by default.** The deep-link *parsing* ships wired up
   (`Chat Example/Loops/DeepLink.swift`, handled in `Chat Example/LoopsAIShowcaseApp.swift`), but the
   app ships with **no entitlements file and no Associated Domains capability**, so nothing routes
   into it yet. That is deliberate: Associated Domains is a provisioned capability that free personal
   Apple Developer teams cannot use, and enabling it by default would break device installs for
   everyone evaluating the example.

   To turn it on you need a **paid** Apple Developer team and a domain you control:

   1. Target `Loops AI Showcase` → Signing & Capabilities → **+ Capability** → **Associated
      Domains**, and add `applinks:your-domain.example`. Xcode creates the entitlements file and
      wires `CODE_SIGN_ENTITLEMENTS` for you.
   2. Host an `apple-app-site-association` file on that domain for your app id.

   The parser resolves the last path segment against the bundled catalog — a product code, or the
   product name as a slug — and opens the app's own product page. A link that resolves to no product
   opens the chat instead:

   ```
   https://<your-domain>/products/<PRODUCT_CODE>
   https://<your-domain>/products/<product-name-slug>
   ```

   The same handler is also attached to `.onOpenURL`, which covers custom URL schemes. This example
   registers no `CFBundleURLTypes` entry, so that path never fires as shipped — add one to your own
   `Info.plist` if you want a custom scheme.

6. **Build and run** on an iOS 26 simulator or device.

---

## Configuration file

All Loops AI settings live in one property list, read at runtime through `Bundle.main` by
`Chat Example/Loops/LoopsConfig.swift`. That enum is the single place app code reads configuration
from.

| Key | Meaning |
| :-- | :-- |
| `AGENT_ID` | Your Loops AI agent id. Shown in Profile → Loops AI Agent → Agent ID. |
| `CHAT_HOST_URL` | Leave **blank** for production (`chat.loopsai.com`). Set an `http://` or `https://` origin to point the SDK at an on-premise chat host. |
| `ANALYTICS_SINK_URL` | Optional first-party analytics ingest endpoint. Blank by default. |

Both URL keys accept `http` and `https` origins only. Anything else — a bare hostname, a leftover
placeholder, a whitespace-only value — is treated as unset and silently falls back to production
rather than producing a broken origin. The same is true of a missing key, so a copy of the template
with only `AGENT_ID` filled in behaves exactly like the default.

`CHAT_HOST_URL` fills in the **Custom host** target of the picker in Profile → Environment. That
picker has two entries — `Production` (`chat.loopsai.com`) and `Custom host` — and the Endpoint row
beneath it shows the origin the selected target resolves to. The app preselects `Custom host` when
`CHAT_HOST_URL` holds a valid origin and `Production` otherwise; switching is live and applies to the
next chat open. With `CHAT_HOST_URL` blank, `Custom host` has no origin to use and is handed to the
SDK as production.

**Where the two files live, and why.** The committed `LoopsConfig.plist.template` sits at the example
root, one level **above** `Chat Example/`. Everything inside that folder is a synchronized group and
is copied into the app bundle automatically, so keeping the template outside it guarantees a
`YOUR_AGENT_ID` placeholder can never ship in a built app. This is the same placement, for the same
reason, as `GoogleService-Info.plist.sample`. The two suffixes mean different things: `.template` is
**copy and fill in by hand**, while `.sample` is a never-edit shape reference you replace wholesale
with a vendor-generated file.

**The project builds without it.** A fresh clone has only the template, and nothing in
`Chat Example.xcodeproj` references `LoopsConfig.plist`, so the project opens and compiles unchanged.
At runtime the lookup simply finds nothing: the agent id degrades to the literal `YOUR_AGENT_ID`
(visible in Profile → Agent ID), the environment stays production, and the analytics sink stays a
no-op. The storefront, product detail, search, bag, theming and the Captured Events panel all work;
every chat surface fails to load, because the chat URL resolves to
`https://chat.loopsai.com/YOUR_AGENT_ID`. That is the behaviour the example ships with today — a
missing config file is never a build error or a crash.

Because the plist is a bundled resource it is re-copied on the next build, so editing it needs only a
rebuild, not a project reload.

---

## Register your products

Try-on, sizing, "ask about this product" and AI product search only resolve for product codes that
are **registered for your agent** on the Loops AI platform.

The bundled 56-item AURA catalog (`Chat Example/Catalog/catalog.json`) is display-only until you
either register those codes for your agent or swap the catalog for your own products.

`Chat Example/Model/Product.swift` → `sdkProductContext` is the exact `[String: String]` shape the
SDK expects:

```swift
[
    "productCode": code,
    "productName": name,
    "category": category.rawValue,
    "price": String(Int(price)),
    "currency": currency,
    "image": baseImageUrl,
]
```

`productCode` is the field the platform matches on. The rest is display context for the assistant.

> ⚠️ **`image` must be a publicly reachable absolute `https://` URL in your own app.** The bundled
> demo catalog stores `baseImageUrl` as an on-device asset path (`/catalog/images/<code>.jpg`), which
> is fine for rendering the local storefront but is not fetchable by the chat runtime, so the
> assistant's quoted-product card renders without an image. When you swap in your own catalog, put a
> real hosted URL in `baseImageUrl` — or drop the `image` key entirely if you have none.

---

## What this example demonstrates

| App behaviour | SDK surface |
| :-- | :-- |
| Open assistant (FAB) | present `LoopsAIChatViewController` in a `.sheet` |
| Virtual Try-On (PDP) | `startVirtualTryOn(product:)` |
| Find My Size | `suggestSize()` |
| Ask about this product | `quoteProduct(product:)` |
| AI product search | `openWithSearch(_:productsOnly: true)` with `startFresh: true` |
| Product context | `updateContext(_:)` inside `loopsAIChatDidBecomeReady` |
| Close / open URL | `loopsAIChatDidRequestClose`, `loopsAIChat(_:didRequestOpenURL:)` → own product page for catalog links, otherwise `presentInAppBrowser(url:)` |
| SDK analytics in | `loopsAIChat(_:didEmitAnalyticsEvent:)` → in-app log + GA4 |
| Host analytics out | `LoopsAnalyticsDispatcher(sink:customer:)` + `LoopsAnalyticsEvent(event:params:context:)` |
| Reset | `LoopsAIChat.resetAllData()` |
| Universal Links (opt-in, see step 5) | `DeepLink` → native product page |

**Read `Chat Example/Loops/LoopsChatContainer.swift` first.** It is the whole integration: the
`UIViewControllerRepresentable` wrapper, the `LoopsAIChatDelegate` conformance, and the one-shot
intent that fires once the bridge is ready.

Then read `Chat Example/Views/Chat/ChatPresenter.swift` for presentation. The chat is shown in a
sheet with `.presentationDetents([.large])`, and the sheet's own header holds the close button next
to the grabber, so the config sets `showCloseButton: false` — one close affordance, exactly like the
Android example's bottom sheet. If you present the SDK without a header of your own, turn the close
button back on.

### Close overlays when you dismiss the chat

`LoopsAIChatConfig.keepAliveEnabled` defaults to `true`, so the chat WebView is pooled: dismissing
the sheet does **not** reload the web runtime, which is what makes the next open instant. The flip
side is that the runtime's in-memory state survives — including a full-screen overlay the user left
open, such as Find My Size or Virtual Try-On. Reopen the chat and you land on that overlay instead of
the conversation.

So a host app should ask the runtime to close its overlays on the way out, while the controller is
still alive. This example does it in `Chat Example/Loops/LoopsChatContainer.swift`:
`loopsAIChatDidRequestClose` calls `closeOverlays()` before dismissing, and the small
`LoopsAIChatViewController` subclass at the bottom of the file calls it from `willMove(toParent:)`
and `viewDidDisappear(_:)` — ahead of `super`, which is where the SDK hands its engine back to the
pool — with `deinit` as a last-resort fallback. That covers interactive swipe-to-dismiss as well as
the SDK's own close callback. **The ordering matters:** once the controller has been torn down the
call is a silent no-op and the stale overlay returns on the next open. Do not reach for
`keepAliveEnabled: false` here — the goal is to reset overlay state, not to give up the warm runtime.

---

## Adding the SDK to your own app

In Xcode: **File → Add Package Dependencies…**, enter

```
https://github.com/loopsmartai/loopsai-sdk-ios
```

choose **Up to Next Major Version** starting at `1.0.2`, and add the `LoopsAIChatSDK` library product
to your app target. Then `import LoopsAIChatSDK`.

---

## Google Analytics (optional)

This example ships a reference Firebase Analytics forwarding path so you can see how the SDK's
canonical analytics events map to GA4 `logEvent` calls. No real Firebase project is bundled — you
supply your own.

### How events flow

1. The SDK surfaces every canonical event to the host: bridge-relayed events arrive via
   `LoopsAIChatDelegate.loopsAIChat(_:didEmitAnalyticsEvent:)`, and the app's own commerce events
   (`add_to_cart`, `begin_checkout`, `purchase`) are fed through a `BlockAnalyticsAdapter` on the
   `LoopsAnalyticsDispatcher`.
2. Both paths call `GoogleAnalyticsForwarder.forward(event)` in
   `Chat Example/Loops/GoogleAnalyticsForwarder.swift`, which maps the canonical payload to GA4
   params and calls `Analytics.logEvent(event.event, parameters:)`. `ecommerce.items` is mapped to
   the GA4 `AnalyticsParameterItems` array; only string and number fields are forwarded, because GA4
   rejects nested values.

### What you must supply

1. Create a Firebase project and register an iOS app using **your own** bundle id — the one you set
   in step 3 above, not `com.example.loopsaichatexample`.
2. Download the real `GoogleService-Info.plist` and drop it into `Chat Example/`. The reference
   `GoogleService-Info.plist.sample` sits one level up, at the example root, so the placeholder file
   is never copied into the app bundle — it shows the expected key set with `YOUR_` placeholders and
   contains no real credentials. Do not rename or hand-edit it; use the file Firebase generates. Your
   real file is git-ignored, so credentials never land in version control.
3. Nothing else — the `FirebaseAnalytics` product from `firebase-ios-sdk` is already wired into the
   Xcode project.

Without a real `GoogleService-Info.plist` the app still runs: `GoogleAnalyticsForwarder` detects the
missing config and no-ops, `FirebaseApp.configure()` is skipped, and the Captured Events panel
(Profile → Developer Settings → Captured events) keeps working.

Native forwarding covers the SDK's canonical event registry only. The forwarder does not invent or
expand events beyond what the SDK emits.

---

## Notes

- **Bundled resources are flat.** The project uses a synchronized folder group, so
  `Catalog/catalog.json` and `Catalog/images/*.jpg` are flattened into the bundle root and looked up
  by bare filename. Reorganizing those folders, or re-adding them as a blue folder reference, yields
  silent placeholder images and a `catalog.json not found` error at launch.
- **Localization** ships English and Turkish (`Chat Example/Localizable.xcstrings`) with an in-app
  language picker in the Profile tab. Prices and analytics are hardcoded to TRY.
- **Checkout is simulated.** No payment is taken, but it emits real canonical `begin_checkout` and
  `purchase` events with a synthetic transaction id, so the full commerce funnel is visible in the
  Captured Events panel and in GA4.
- **First-party analytics sink (`ANALYTICS_SINK_URL`).** `Chat Example/Loops/LoopsConfig.swift`
  exposes an optional `analyticsSinkURL`, read from the `ANALYTICS_SINK_URL` key in
  `LoopsConfig.plist` and consumed in `Chat Example/Data/AppState.swift` as the `sink:` of the
  `LoopsAnalyticsDispatcher`. It is empty by default, which means the first-party sink is a no-op —
  nothing is posted anywhere, and GA4 forwarding and the Captured Events panel are unaffected. Set it
  to your own ingest endpoint only if you want a copy of the canonical events delivered to a backend
  you run; contact us at [loopsai.com/contact-us](https://loopsai.com/contact-us) if you need a Loops
  AI-hosted endpoint. This field is iOS-only in these examples; the Android example has no
  equivalent.
