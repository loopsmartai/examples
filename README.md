<div align="center">

# Loops AI Chat SDK — Examples

**Runnable reference apps for embedding the Loops AI Chat SDK natively — Android and iOS**

[![Android](https://img.shields.io/badge/Android-Kotlin%20%2B%20Jetpack%20Compose-3DDC84?logo=android&logoColor=white)](./android-chat-example)
[![iOS](https://img.shields.io/badge/iOS-Swift%20%2B%20SwiftUI-000000?logo=apple&logoColor=white)](./ios-chat-example)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](./LICENSE)
[![Docs](https://img.shields.io/badge/Docs-loopsai.com-6E56CF)](https://test-docs.loopsai.com/docs/integrations/sdks)

**[English](./README.md)** · [Türkçe](./README.tr.md)

</div>

Loops AI is an AI shopping assistant for e-commerce: a conversational surface that answers product
questions, runs virtual try-on and size suggestion, and searches your catalog in natural language.
This repository holds the official, runnable reference apps that show how to embed the Loops AI Chat
SDK in a native e-commerce app — the same fictional storefront ("AURA") built twice, on Android and
on iOS, so the two integrations can be read side by side.

<details>
<summary><strong>Contents</strong></summary>

- [Examples](#examples)
- [Full SDK documentation](#full-sdk-documentation)
- [What both examples demonstrate](#what-both-examples-demonstrate)
- [Get an agent id](#get-an-agent-id)
- [Before you run anything](#before-you-run-anything)
  - [Running without an agent id](#running-without-an-agent-id)
- [Repository layout](#repository-layout)
- [License](#license)

</details>

---

## Examples

| Example | Platform | Language / UI | Tooling | SDK |
| --- | --- | --- | --- | --- |
| [android-chat-example](./android-chat-example/README.md) | Android, minSdk 24 (compileSdk 35) | Kotlin + Jetpack Compose | JDK 17, Android Studio Ladybug (2024.2.1) or newer — AGP 8.7.3 / Gradle 8.10.2 | `com.github.loopsmartai:loopsai-sdk-android` (Gradle, via [JitPack](https://jitpack.io)) |
| [ios-chat-example](./ios-chat-example/README.md) | iOS 26.0+ | Swift + SwiftUI | **Xcode 26.4 or newer** | `LoopsAIChatSDK` (Swift Package Manager) |

The iOS example requires Xcode 26.4+ and iOS 26.0+ because the showcase UI uses iOS 26-only SwiftUI
APIs. The Chat SDK itself supports older iOS versions; only this demo app does not.

---

## Full SDK documentation

These examples show one integration end to end; the full API reference, configuration options, and
per-platform quickstarts live in the docs:

- SDK overview — [English](https://test-docs.loopsai.com/docs/integrations/sdks) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks)
- Android SDK — [English](https://test-docs.loopsai.com/docs/integrations/sdks/android) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks/android)
- Android quickstart — [English](https://test-docs.loopsai.com/docs/integrations/sdks/android/quickstart) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks/android/quickstart)
- iOS SDK — [English](https://test-docs.loopsai.com/docs/integrations/sdks/ios) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks/ios)
- iOS quickstart — [English](https://test-docs.loopsai.com/docs/integrations/sdks/ios/quickstart) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks/ios/quickstart)

---

## What both examples demonstrate

- Hosting the chat surface inside a native screen of your own app.
- Passing product context (the item currently on screen) and user context (who is shopping).
- Firing exactly one deep action once the chat reports that it is ready — virtual try-on, size
  suggestion, AI product search, or ask-about-this-product.
- Handling the close callback and the open-URL callback so the host app stays in control of
  navigation.
- Receiving canonical analytics events from the SDK and forwarding them to Google Analytics 4.
- Emitting the host app's own commerce events (`add_to_cart`, `begin_checkout`, `purchase`) in the
  same canonical envelope, through the same forwarding path.
- A live in-app event inspector, so you can see every event without attaching a debugger.
- Wiping all SDK state (conversation, cached identity) from the host app.

---

## Get an agent id

The agent id is the one credential these examples require.

1. Sign in at **[platform.loopsai.com](https://platform.loopsai.com/sign-in)**, or create an
   account at **[platform.loopsai.com/sign-up](https://platform.loopsai.com/sign-up)**.
2. Open the **Configurator** and copy the agent id of the agent you want to embed.
3. Put it in the example's own configuration file — a copy you create from the committed template.
   Both destination files are git-ignored and must never be committed:
   - Android — copy `android-chat-example/loops.properties.template` to
     `android-chat-example/loops.properties`, then set `loops.agentId`. See
     [Configuration file](./android-chat-example/README.md#configuration-file).
   - iOS — copy `ios-chat-example/LoopsConfig.plist.template` to
     `ios-chat-example/Chat Example/LoopsConfig.plist`, then set `AGENT_ID`. See
     [Configuration file](./ios-chat-example/README.md#configuration-file).

> ⚠️ **Do not paste your agent id into `LoopsConfig.kt` or `LoopsConfig.swift`.** Those two source
> files are tracked by git, and they hold only the placeholder the app falls back to when no
> configuration file is present. An id pasted there would be committed.

Everything else about the assistant — your organization, which flows are enabled, theming — resolves
server-side from that id.

No account yet, or stuck? Talk to us at **[loopsai.com/contact-us](https://loopsai.com/contact-us)**
or email **support@loopsai.com**.

---

## Before you run anything

Both examples ship with placeholders, never with working credentials.

You need:

- **A Loops AI agent id — required.** See [Get an agent id](#get-an-agent-id) above. The literal
  `YOUR_AGENT_ID` token you fill in by hand lives in **your own copy of the template** —
  `android-chat-example/loops.properties` on Android, `ios-chat-example/Chat Example/LoopsConfig.plist`
  on iOS. That is the only `YOUR_` token you edit. The identically named constant inside
  `LoopsConfig.kt` / `LoopsConfig.swift` is just the fallback used when no configuration file is
  present — leave it alone.
- **A Firebase project — optional.** Only needed if you want the GA4 forwarding path to do
  something. Both examples run fine without it; analytics forwarding no-ops and the in-app event
  inspector still works.

**The `.template` files are the ones you copy and fill in.**
`android-chat-example/loops.properties.template` and `ios-chat-example/LoopsConfig.plist.template`
are committed with placeholders only. You copy each one to the destination its example's README
gives, fill in your agent id, and that destination is git-ignored so your credential never reaches
version control.

**The `.sample` credential files are shape references, not fill-in templates.**
`android-chat-example/app/google-services.json.sample` and
`ios-chat-example/GoogleService-Info.plist.sample` show the key set Firebase produces so you can see
what is expected. They also contain `YOUR_` tokens, but you never hand-edit or rename them — you
download the real file Firebase generates for your own project and drop it in at the path each
example's README gives. A hand-edited sample will be rejected at runtime.

### Running without an agent id

You can run both apps before you have a credential, and it is worth knowing what that looks like.
With the shipped default the chat URL resolves to `https://chat.loopsai.com/YOUR_AGENT_ID`, so:

- The AURA storefront, product pages, search, bag and the Captured Events inspector all work.
- Every chat surface — the FAB, virtual try-on, size suggestion, AI search, ask-about-this-product —
  fails to load.

That is expected, not a broken SDK. Set a real agent id and the chat surfaces come up.

The iOS bundle identifier ships as `com.example.loopsaichatexample`, a reserved documentation name
that has to stay syntactically valid where a bare `YOUR_...` string would not. Replace it with your
own reverse-DNS identifier.

The bundled AURA catalog is fictional demo data. The AI product actions (virtual try-on, size
suggestion, AI search, ask-about-this-product) only return results for product codes registered for
your own agent, so with the demo catalog they will open the chat but resolve nothing — register your
own products, or swap in your own catalog, to see them end to end.

Per-example setup is documented in each example's own README; this page does not repeat it.

---

## Repository layout

```
.
├── LICENSE                              MIT — applies to the example code in this repository
├── README.md                            this page (English)
├── README.tr.md                         Turkish translation of this page
├── android-chat-example/                Kotlin + Jetpack Compose storefront
│   ├── README.md / README.tr.md         setup and integration guide
│   ├── loops.properties.template        copy to loops.properties and fill in
│   └── app/google-services.json.sample  shape reference — never edit, replace wholesale
└── ios-chat-example/                    Swift + SwiftUI storefront
    ├── README.md / README.tr.md         setup and integration guide
    ├── LoopsConfig.plist.template       copy to "Chat Example/LoopsConfig.plist" and fill in
    └── GoogleService-Info.plist.sample  shape reference — never edit, replace wholesale
```

---

## License

The example code in this repository is released under the [MIT License](./LICENSE) so you can copy
it straight into your own app.

Three things are **not** covered by that license:

- **The Loops AI Chat SDK** — a separate, proprietary product. Its terms live with each SDK
  distribution: [loopsai-sdk-android](https://github.com/loopsmartai/loopsai-sdk-android) and
  [loopsai-sdk-ios](https://github.com/loopsmartai/loopsai-sdk-ios).
- **Loops AI brand assets** — the name, logo, and app icons are trademarks. Swap in your own
  before shipping a derivative.
- **Demo product photography** — the catalog images exist so the examples run with realistic
  content. Replace them for any use beyond evaluation.

See [LICENSE](./LICENSE) for the exact wording.
