<div align="center">

# Loops AI Chat SDK — Örnekler

**Loops AI Chat SDK'yi native olarak gömmek için çalıştırılabilir referans uygulamalar — Android ve iOS**

[![Android](https://img.shields.io/badge/Android-Kotlin%20%2B%20Jetpack%20Compose-3DDC84?logo=android&logoColor=white)](./android-chat-example)
[![iOS](https://img.shields.io/badge/iOS-Swift%20%2B%20SwiftUI-000000?logo=apple&logoColor=white)](./ios-chat-example)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](./LICENSE)
[![Docs](https://img.shields.io/badge/Docs-loopsai.com-6E56CF)](https://test-docs.loopsai.com/tr/docs/integrations/sdks)

[English](./README.md) · **[Türkçe](./README.tr.md)**

</div>

Loops AI, e-ticaret için bir yapay zeka alışveriş asistanıdır: ürün sorularını yanıtlayan, sanal
deneme ve beden önerisi çalıştıran, kataloğunuzda doğal dilde arama yapabilen bir sohbet yüzeyi. Bu
repo, Loops AI Chat SDK'sini native bir e-ticaret uygulamasına nasıl gömeceğinizi gösteren resmi ve
çalıştırılabilir referans uygulamaları barındırır — aynı kurgusal mağaza ("AURA") iki kez inşa
edilmiş: biri Android'de, biri iOS'ta; böylece iki entegrasyon yan yana okunabilir.

<details>
<summary><strong>İçindekiler</strong></summary>

- [Örnekler](#örnekler)
- [Tam SDK dokümantasyonu](#tam-sdk-dokümantasyonu)
- [Her iki örneğin de gösterdikleri](#her-iki-örneğin-de-gösterdikleri)
- [Aracı kimliği (agent id) edinme](#aracı-kimliği-agent-id-edinme)
- [Bir şey çalıştırmadan önce](#bir-şey-çalıştırmadan-önce)
  - [Aracı kimliği olmadan çalıştırmak](#aracı-kimliği-olmadan-çalıştırmak)
- [Repo yapısı](#repo-yapısı)
- [Lisans](#lisans)

</details>

---

## Örnekler

| Örnek | Platform | Dil / UI | Araçlar | SDK |
| --- | --- | --- | --- | --- |
| [android-chat-example](./android-chat-example/README.tr.md) | Android, minSdk 24 (compileSdk 35) | Kotlin + Jetpack Compose | JDK 17, Android Studio Ladybug (2024.2.1) veya üstü — AGP 8.7.3 / Gradle 8.10.2 | `com.github.loopsmartai:loopsai-sdk-android` (Gradle, [JitPack](https://jitpack.io) üzerinden) |
| [ios-chat-example](./ios-chat-example/README.tr.md) | iOS 26.0+ | Swift + SwiftUI | **Xcode 26.4 veya üstü** | `LoopsAIChatSDK` (Swift Package Manager) |

iOS örneği Xcode 26.4+ ve iOS 26.0+ gerektirir, çünkü vitrin arayüzü yalnızca iOS 26'da bulunan
SwiftUI API'lerini kullanır. Chat SDK'nın kendisi daha eski iOS sürümlerini destekler; desteklemeyen
yalnızca bu demo uygulamadır.

---

## Tam SDK dokümantasyonu

Bu örnekler bir entegrasyonu uçtan uca gösterir; tam API referansı, yapılandırma seçenekleri ve
platform bazlı hızlı başlangıç rehberleri dokümantasyonda yer alır:

- SDK genel bakış — [English](https://test-docs.loopsai.com/docs/integrations/sdks) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks)
- Android SDK — [English](https://test-docs.loopsai.com/docs/integrations/sdks/android) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks/android)
- Android hızlı başlangıç — [English](https://test-docs.loopsai.com/docs/integrations/sdks/android/quickstart) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks/android/quickstart)
- iOS SDK — [English](https://test-docs.loopsai.com/docs/integrations/sdks/ios) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks/ios)
- iOS hızlı başlangıç — [English](https://test-docs.loopsai.com/docs/integrations/sdks/ios/quickstart) ·
  [Türkçe](https://test-docs.loopsai.com/tr/docs/integrations/sdks/ios/quickstart)

---

## Her iki örneğin de gösterdikleri

- Sohbet yüzeyini kendi uygulamanızın native bir ekranı içinde barındırmak.
- Ürün bağlamını (ekranda o an görüntülenen ürün) ve kullanıcı bağlamını (alışveriş yapan kişi)
  iletmek.
- Sohbet hazır olduğunu bildirdiğinde tam olarak bir derin eylem tetiklemek — sanal deneme, beden
  önerisi, yapay zeka ürün araması veya bu ürün hakkında sor.
- Kapatma callback'ini ve URL açma callback'ini yöneterek gezinmenin kontrolünü ana uygulamada
  tutmak.
- SDK'dan gelen kanonik analiz olaylarını alıp Google Analytics 4'e iletmek.
- Ana uygulamanın kendi ticaret olaylarını (`add_to_cart`, `begin_checkout`, `purchase`) aynı
  kanonik zarfla, aynı iletim yolundan yaymak.
- Bir hata ayıklayıcı bağlamadan tüm olay akışını görebileceğiniz canlı bir uygulama içi olay
  denetleyicisi.
- Ana uygulamadan tüm SDK durumunu (konuşma, önbelleğe alınmış kimlik) temizlemek.

---

## Aracı kimliği (agent id) edinme

Bu örneklerin gerektirdiği tek kimlik bilgisi aracı kimliğidir (agent id).

1. **[platform.loopsai.com](https://platform.loopsai.com/sign-in)** adresinden giriş yapın ya da
   **[platform.loopsai.com/sign-up](https://platform.loopsai.com/sign-up)** adresinden bir hesap
   oluşturun.
2. **Configurator**'ı açın ve gömmek istediğiniz ajanın aracı kimliğini kopyalayın.
3. Bunu örneğin kendi yapılandırma dosyasına yazın — commit edilmiş şablondan oluşturduğunuz bir
   kopyaya. Her iki hedef dosya da git tarafından yok sayılır (gitignore) ve asla commit
   edilmemelidir:
   - Android — `android-chat-example/loops.properties.template` dosyasını
     `android-chat-example/loops.properties` olarak kopyalayın, ardından `loops.agentId`'yi ayarlayın.
     Bkz. [Yapılandırma dosyası](./android-chat-example/README.tr.md#yapılandırma-dosyası).
   - iOS — `ios-chat-example/LoopsConfig.plist.template` dosyasını
     `ios-chat-example/Chat Example/LoopsConfig.plist` olarak kopyalayın, ardından `AGENT_ID`'yi
     ayarlayın. Bkz. [Yapılandırma dosyası](./ios-chat-example/README.tr.md#yapılandırma-dosyası).

> ⚠️ **Aracı kimliğinizi `LoopsConfig.kt` veya `LoopsConfig.swift` içine yapıştırmayın.** Bu iki
> kaynak dosya git tarafından takip edilir ve yalnızca hiçbir yapılandırma dosyası yokken
> uygulamanın geri döndüğü placeholder'ı içerir. Oraya yapıştırılan bir kimlik commit edilmiş olur.

Asistanla ilgili geri kalan her şey — organizasyonunuz, hangi akışların etkin olduğu, tema — sunucu
tarafında bu kimlikten çözülür.

Henüz hesabınız yok mu, ya da takıldınız mı? **[loopsai.com/contact-us](https://loopsai.com/contact-us)**
adresinden bize ulaşın ya da **support@loopsai.com** adresine e-posta gönderin.

---

## Bir şey çalıştırmadan önce

Her iki örnek de yalnızca placeholder'larla gelir, çalışan kimlik bilgileriyle değil.

İhtiyacınız olanlar:

- **Bir Loops AI aracı kimliği — zorunlu.** Yukarıdaki [Aracı kimliği (agent id) edinme](#aracı-kimliği-agent-id-edinme)
  bölümüne bakın. Elle doldurduğunuz `YOUR_AGENT_ID` değeri **şablonun kendi kopyanızda** bulunur —
  Android'de `android-chat-example/loops.properties`, iOS'ta
  `ios-chat-example/Chat Example/LoopsConfig.plist`. Düzenleyeceğiniz tek `YOUR_` token'ı budur.
  `LoopsConfig.kt` / `LoopsConfig.swift` içindeki aynı adlı sabit, hiçbir yapılandırma dosyası yokken
  kullanılan fallback'tir — ona dokunmayın.
- **Bir Firebase projesi — opsiyonel.** Yalnızca GA4 iletim yolunun bir şey yapmasını istiyorsanız
  gereklidir. Her iki örnek de onsuz sorunsuz çalışır; analiz iletimi no-op olur ve uygulama içi olay
  denetleyicisi yine de çalışmaya devam eder.

**Kopyalayıp doldurduğunuz dosyalar `.template` dosyalarıdır.**
`android-chat-example/loops.properties.template` ve `ios-chat-example/LoopsConfig.plist.template`
yalnızca placeholder'larla commit edilmiştir. Her birini örneğin kendi README'sinin verdiği hedefe
kopyalar, aracı kimliğinizi doldurursunuz ve o hedef dosya git tarafından yok sayıldığı için kimlik
bilginiz asla versiyon kontrolüne ulaşmaz.

**`.sample` kimlik bilgisi dosyaları doldurulacak şablonlar değil, şekil referanslarıdır.**
`android-chat-example/app/google-services.json.sample` ve
`ios-chat-example/GoogleService-Info.plist.sample`, Firebase'in ürettiği anahtar kümesini gösterir,
böylece neyin beklendiğini görebilirsiniz. Bunlar da `YOUR_` token'ları içerir, ama bunları elle
düzenlemez ya da yeniden adlandırmazsınız — Firebase'in kendi projeniz için ürettiği gerçek dosyayı
indirir ve her örneğin README'sinin verdiği yola bırakırsınız. Elle düzenlenmiş bir sample, çalışma
zamanında reddedilir.

### Aracı kimliği olmadan çalıştırmak

Her iki uygulamayı da bir kimlik bilginiz olmadan önce çalıştırabilirsiniz ve bunun neye benzediğini
bilmekte fayda var. Gönderilen varsayılanla sohbet URL'si `https://chat.loopsai.com/YOUR_AGENT_ID`
adresine çözülür, dolayısıyla:

- AURA mağazası, ürün sayfaları, arama, sepet ve Captured Events denetleyicisi hepsi çalışır.
- Her sohbet yüzeyi — FAB, sanal deneme, beden önerisi, yapay zeka araması, bu ürün hakkında sor —
  yüklenemez.

Bu beklenen bir durumdur, bozuk bir SDK değil. Gerçek bir aracı kimliği ayarlayın, sohbet yüzeyleri
gelsin.

iOS bundle identifier'ı `com.example.loopsaichatexample` olarak gönderilir; bu, sözdizimsel olarak
geçerli kalması gereken, çıplak bir `YOUR_...` dizesinin kalamayacağı ayrılmış bir dokümantasyon
adıdır. Bunu kendi ters-DNS tanımlayıcınızla değiştirin.

Paketlenen AURA kataloğu kurgusal demo verisidir. Yapay zeka ürün eylemleri (sanal deneme, beden
önerisi, yapay zeka araması, bu ürün hakkında sor) yalnızca kendi ajanınız için kayıtlı ürün kodları
için sonuç döndürür; dolayısıyla demo katalogla sohbeti açarlar ama hiçbir şey çözemezler — uçtan uca
görmek için kendi ürünlerinizi kaydedin ya da kendi kataloğunuzu takın.

Örnek başına kurulum, her örneğin kendi README'sinde belgelenmiştir; bu sayfa onu tekrar etmez.

---

## Repo yapısı

```
.
├── LICENSE                              MIT — bu repodaki örnek koda uygulanır
├── README.md                            bu sayfa (İngilizce)
├── README.tr.md                         bu sayfanın Türkçe çevirisi
├── android-chat-example/                Kotlin + Jetpack Compose mağazası
│   ├── README.md / README.tr.md         kurulum ve entegrasyon rehberi
│   ├── loops.properties.template        loops.properties olarak kopyalayıp doldurun
│   └── app/google-services.json.sample  şekil referansı — asla düzenlemeyin, bütünüyle değiştirin
└── ios-chat-example/                    Swift + SwiftUI mağazası
    ├── README.md / README.tr.md         kurulum ve entegrasyon rehberi
    ├── LoopsConfig.plist.template       "Chat Example/LoopsConfig.plist" olarak kopyalayıp doldurun
    └── GoogleService-Info.plist.sample  şekil referansı — asla düzenlemeyin, bütünüyle değiştirin
```

---

## Lisans

Bu repodaki örnek kod, kendi uygulamanıza doğrudan kopyalayabilmeniz için
[MIT Lisansı](./LICENSE) altında yayınlanmıştır.

Şu üç şey bu lisansın **kapsamında değildir**:

- **Loops AI Chat SDK** — ayrı, tescilli bir ürün. Koşulları her SDK dağıtımıyla birlikte gelir:
  [loopsai-sdk-android](https://github.com/loopsmartai/loopsai-sdk-android) ve
  [loopsai-sdk-ios](https://github.com/loopsmartai/loopsai-sdk-ios).
- **Loops AI marka varlıkları** — isim, logo ve uygulama ikonları ticari markadır. Bir türev
  ürünü göndermeden önce kendi varlıklarınızla değiştirin.
- **Demo ürün fotoğrafları** — katalog görselleri, örneklerin gerçekçi içerikle çalışması için
  vardır. Değerlendirme dışındaki her kullanım için bunları değiştirin.

Tam metin için [LICENSE](./LICENSE) dosyasına bakın.
