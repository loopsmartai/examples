<div align="center">

# Loops AI Chat SDK — Android Örneği

**AURA — Loops AI Chat SDK'sini uçtan uca barındıran bir Kotlin + Jetpack Compose demo mağazası**

[![Android](https://img.shields.io/badge/Android-minSdk%2024%20%C2%B7%20compileSdk%2035-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)](https://developer.android.com/jetpack/compose)
[![JDK](https://img.shields.io/badge/JDK-17-ED8B00?logo=openjdk&logoColor=white)](https://adoptium.net)
[![Chat SDK](https://img.shields.io/badge/Chat%20SDK-1.0.4-1F6FEB)](https://github.com/loopsmartai/loopsai-sdk-android)
[![Docs](https://img.shields.io/badge/Docs-loopsai.com-6E56CF)](https://test-docs.loopsai.com/tr/docs/integrations/sdks/android)

[English](./README.md) · **[Türkçe](./README.tr.md)**

</div>

**AURA** adında, Loops AI Chat SDK'sini uçtan uca barındıran bir Jetpack Compose demo mağazası: ürün
kataloğunda gezinin, bir ürün detay sayfası açın, canlı ajan üzerinde Virtual Try-On ve Find My Size
çalıştırın, yerel bir aramayı yapay zeka aramasına yükseltin, demo bir sepetle ödeme akışını
tamamlayın ve SDK'nın yaydığı her analiz olayının yerleşik denetleyiciye düşüşünü izleyin. Eksiksiz
ve çalıştırılabilir bir referans ana uygulamadır — yalnızca tek bir dosya okuyacaksanız o dosya
`chat/ChatSheetFragment.kt` olsun.

<details>
<summary><strong>İçindekiler</strong></summary>

- [Ön koşullar](#ön-koşullar)
- [Kimlik bilgilerinizi edinin](#kimlik-bilgilerinizi-edinin)
- [Kurulum](#kurulum)
- [Yapılandırma dosyası](#yapılandırma-dosyası)
- [Ürünlerinizi kaydedin](#ürünlerinizi-kaydedin)
- [Bu örneğin gösterdikleri](#bu-örneğin-gösterdikleri)
- [Sohbeti sunmak](#sohbeti-sunmak)
  - [Bottom sheet ne yapar](#bottom-sheet-ne-yapar)
  - [Sohbeti kapatırken overlay'leri kapatın](#sohbeti-kapatırken-overlayleri-kapatın)
  - [Pencere inset'leri ana uygulamanın işidir](#pencere-insetleri-ana-uygulamanın-işidir)
- [SDK bağımlılığı](#sdk-bağımlılığı)
- [Google Analytics (opsiyonel)](#google-analytics-opsiyonel)
  - [Olaylar nasıl akar](#olaylar-nasıl-akar)
  - [Sizin sağlamanız gerekenler](#sizin-sağlamanız-gerekenler)
- [Kendi sürümünüzü yayınlarken notlar](#kendi-sürümünüzü-yayınlarken-notlar)

</details>

---

## Ön koşullar

| Gereksinim | Ayrıntılar |
| :-- | :-- |
| JDK | 17 |
| Android Studio | **Ladybug (2024.2.1) veya üstü.** Bu proje Android Gradle Plugin 8.7.3 / Gradle 8.10.2 üzerindedir; daha eski bir Studio, projeyi senkronizasyon sırasında "The project is using an incompatible version of the Android Gradle plugin" diyerek reddeder ve ardından derlemeyi bozan bir sürüm düşürme önerir. |
| Android SDK | `compileSdk 35` kurulu olmalı |
| Cihaz veya emülatör | API 24 (`minSdk 24`) veya üstü |
| Loops AI aracı kimliği | Aşağıdaki [Kimlik bilgilerinizi edinin](#kimlik-bilgilerinizi-edinin) bölümüne bakın |

---

## Kimlik bilgilerinizi edinin

- **Aracı kimliği (agent id)** — [platform.loopsai.com](https://platform.loopsai.com/sign-in)
  adresinden giriş yapın (ya da [kayıt olun](https://platform.loopsai.com/sign-up)) ve aracı
  kimliğini Configurator'dan kopyalayın. Adım adım anlatım için
  [Aracı kimliği (agent id) edinme](../README.tr.md#aracı-kimliği-agent-id-edinme) bölümüne bakın.
  SDK'nın gerektirdiği tek değer budur; organizasyon, etkin akışlar ve tema aracı kimliğinden sunucu
  tarafında çözülür.
- **Bir Firebase projesi** — opsiyoneldir ve yalnızca örneğin analizleri GA4'e iletmesini
  istiyorsanız gereklidir. Uygulama, Firebase olmadan da derlenir ve çalışır.

Elle doldurduğunuz tek değer, `loops.properties.template` dosyasını kopyalayarak oluşturduğunuz
`loops.properties` yapılandırma dosyasındaki `loops.agentId` değeridir. Bir `.template` dosyası
kopyalanmak ve doldurulmak içindir. `.sample` farklı çalışır: `app/google-services.json.sample`
içindeki `YOUR_` token'ları yalnızca bir şekil referansıdır — o dosyanın tamamını Firebase'in
ürettiğiyle değiştirirsiniz, asla düzenlemezsiniz.

---

## Kurulum

1. `android-chat-example/` klasörünü Android Studio'da açın. Android Studio ilk açılışta
   `local.properties` dosyasını üretir; bu dosya git tarafından yok sayılır ve takip edilmemelidir.
   `loops.properties` ise sizin kendi elinizle oluşturduğunuz ayrı ve özel bir dosyadır — Android
   Studio onu asla üretmez ya da yeniden yazmaz.

2. Örnek kökündeki yapılandırma şablonunu kopyalayın ve aracı kimliğinizi doldurun:

   ```bash
   cp loops.properties.template loops.properties
   ```

   ```properties
   loops.agentId=YOUR_AGENT_ID
   ```

3. Gradle'ı senkronize edin ve `app` yapılandırmasını çalıştırın.

   > **İlk senkronizasyon notu.** `com.github.loopsmartai:loopsai-sdk-android:1.0.4` SDK artifact'i
   > JitPack tarafından sunulur; JitPack artifact'i ilk kez istendiğinde derler. İlk senkronizasyon
   > `Could not find com.github.loopsmartai:loopsai-sdk-android:1.0.4` hatasıyla başarısız olursa bir
   > dakika bekleyip tekrar senkronize edin.

---

## Yapılandırma dosyası

`loops.properties`, örnek kökünde `settings.gradle.kts` dosyasının yanında bulunur.
`app/build.gradle.kts` bu dosyayı Gradle yapılandırma zamanında okur ve değerleri `BuildConfig` string
alanları olarak sunar; bunları da
`app/src/main/kotlin/com/loopsai/chatexample/chat/LoopsConfig.kt` okur — o nesne, uygulamanın Loops AI
yapılandırmasını aldığı tek yer olarak kalır.

| Anahtar | Anlamı |
| :-- | :-- |
| `loops.agentId` | Configurator'dan aldığınız Loops AI aracı kimliğiniz. |
| `loops.chatHostUrl` | Barındırılan üretim sohbet host'unu kullanmak için boş bırakın. SDK'yı yerinde (on-premise) bir host'a yönlendirmek için bir `http://` veya `https://` URL'si girin. |

- **Profile → Environment**, iki hedefi çip olarak gösterir; ayrıca seçili hedefin çözüldüğü host'u
  da: `Production` `chat.loopsai.com` demektir, `Custom host` ise `loops.chatHostUrl` içinde ne
  varsa odur (boşken `—`). Geçerli bir URL varsa uygulama `Custom host`'u, yoksa `Production`'ı
  önceden seçer; ikisi arasında çalışma zamanında geçiş yapabilirsiniz ve bir sonraki sohbet
  açılışı yeni hedefi kullanır.
- Dosya git tarafından yok sayılır ve asla commit edilmemelidir. Yalnızca
  `loops.properties.template` takip edilir ve o da yalnızca placeholder'lar içerir.
- **Uygulama bu dosya olmadan da derlenir ve çalışır.** Yeni bir klonda yalnızca şablon vardır.
  Eksik bir dosya, eksik bir anahtar ya da boş bir değer; `YOUR_AGENT_ID` placeholder aracı kimliğine
  ve üretim host'una düşer — asla bir Gradle senkronizasyon hatasına ya da çökmeye yol açmaz.
  `http://` veya `https://` URL'si olmayan bir `loops.chatHostUrl` değeri ayarlanmamış kabul edilir,
  böylece oraya kalmış bir placeholder bozuk bir host seçemez. Bu durumda tam olarak neyin çalışıp
  neyin çalışmadığı için
  [Aracı kimliği olmadan çalıştırmak](../README.tr.md#aracı-kimliği-olmadan-çalıştırmak) bölümüne
  bakın.
- Değerler `BuildConfig` içine derlenir, bu yüzden **`loops.properties` dosyasını düzenledikten sonra
  Gradle'ı senkronize edip yeniden derleyin**; uygulama dosyayı çalışma zamanında yeniden okumaz.

---

## Ürünlerinizi kaydedin

**Yapay zeka eylemlerinin sonuç döndürmesi için zorunludur.** Virtual Try-On, Find My Size ve yapay
zeka ürün araması yalnızca sizin ajanınız için kayıtlı ürün kodlarında sonuç verir. Paketlenen
katalog (`app/src/main/assets/catalog/catalog.json` — TRY cinsinden fiyatlandırılmış 56 kurgusal AURA
ürünü ve `catalog/images/` altında her koda karşılık gelen bir görsel), siz o kodları ajanınız için
kaydedene ya da kendi katalog JSON'unuzu ve görsellerinizi takana kadar **yalnızca gösterim
amaçlıdır**.

SDK'nın beklediği tam yapı,
`app/src/main/kotlin/com/loopsai/chatexample/model/Product.kt` içindeki `sdkProductContext`
değeridir:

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

`productCode`, ajanınız için kayıtlı bir ürünle eşleşmesi gereken anahtardır.

> ⚠️ **Kendi uygulamanızda `image`, herkese açık şekilde erişilebilir mutlak bir `https://` URL'si
> olmalıdır.** Paketlenen demo katalog, `baseImageUrl` değerini cihaz üzerindeki bir asset yolu
> (`/catalog/images/<code>.jpg`) olarak tutar; bu, yerel mağazayı çizmek için sorun değildir ama
> sunucu tarafından çekilemez, dolayısıyla asistanın alıntıladığı ürün kartı görselsiz görünür. Kendi
> kataloğunuzu taktığınızda `baseImageUrl` içine gerçek, barındırılan bir URL koyun — ya da hiç
> görseliniz yoksa `image` anahtarını tamamen çıkarın.

---

## Bu örneğin gösterdikleri

| Uygulama eylemi | SDK çağrısı |
| :-- | :-- |
| Ask AI (FAB / Profile) | `LoopsAIChat.newFragment(config, listener)` |
| Virtual Try-On (PDP) | `fragment.startVirtualTryOn(product)` |
| Find My Size (PDP) | `fragment.suggestSize()` |
| Ürün bağlamı | `onReady` üzerinde `fragment.updateContext(...)` |
| Yapay zeka araması (Search sekmesi) | Yeni bir konuşmayla `fragment.openWithSearch(query, productsOnly = true)` |
| Bu ürün hakkında sor (PDP) | `fragment.quoteProduct(productContext)` |
| Sohbette ürün bağlantısına dokunulması | `LoopsAIChatListener.onOpenUrlRequested` → katalog bağlantıları için kendi ürün ekranınız, aksi hâlde SDK varsayılanı (harici tarayıcı) |
| Gelen SDK analizleri | `LoopsAIChatListener.onAnalyticsEvent` → uygulama içi kayıt + GA4 |
| Giden ana uygulama analizleri | Aynı kanonik zarfla oluşturulan `add_to_cart` / `begin_checkout` / `purchase` |
| Sıfırlama | `LoopsAIChat.resetAllData(context)` |

Uygulamanın geri kalanı sıradan bir Compose mağazasıdır — Shop, ürün detayı, Search, Bag, Profile —
artı bir ağ proxy'si olmadan olay akışını görebilmeniz için bir yakalanan olaylar ekranı ve bir hata
ayıklama overlay'i.

---

## Sohbeti sunmak

SDK size bir `LoopsAIChatFragment` verir; onu **nasıl** sunacağınız ana uygulamanın kararıdır. Bu
örnek her iki deseni de içerir ve her giriş noktasını — FAB, yapay zeka araması ve ürün detayındaki
üç yapay zeka eylemi — `chat/ChatLauncher.kt` içindeki tek `launchChat(...)` üzerinden geçirir;
böylece mağaza hangisinin kullanıldığını hiç bilmez.

| Sunum | Barındıran | Notlar |
| :-- | :-- | :-- |
| Bottom sheet | `chat/ChatSheetFragment.kt`, bir Material 3 `BottomSheetDialogFragment` | **Önerilen varsayılan.** iOS örneğindeki `.large` detent'li `.sheet` sunumunun Android karşılığı. |
| Tam ekran | `chat/ChatActivity.kt`, düz bir `AppCompatActivity` | Alternatif; kod tabanında referans olarak tutuluyor. Sohbet bir overlay değil de bir varış noktası olduğunda buna başvurun. |

Geçiş, `chat/ChatLauncher.kt` dosyasının en üstündeki tek bir sabittir; depoda bottom sheet olarak
gelir:

```kotlin
val CHAT_PRESENTATION = ChatPresentation.BOTTOM_SHEET
```

Bunun yerine `ChatActivity`'yi sunmak için `ChatPresentation.FULL_SCREEN` olarak ayarlayın.

Her iki barındırıcı da aynı dört şeyi yapar: uygulama durumundan `LoopsAIChatConfig`'i oluşturur,
fragment'i commit eder, `onReady` üzerinde ürün ve kullanıcı bağlamını yeniden uygular ve her sunumda
tam olarak bir derin eylem tetikler. `chat/ChatArgs.kt`, bir `ChatIntent`'i — ürün bağlamı, sorgusu
ve `startFresh` bayrağıyla birlikte — `Bundle` olarak her iki barındırıcıya taşıyan ve fragment
üzerinde yeniden oynatan ortak altyapıdır. **Sıralama kritiktir:** `suggestSize()`,
`startVirtualTryOn(...)` ve `sendMessage(...)`, web çalışma zamanı `ready` bildirmeden önce sessizce
düşürülür; eylemin fragment işleminin hemen ardından değil de tek seferlik bir bayrağın arkasında
`onReady` üzerinden tetiklenmesinin nedeni budur. Bunu yanlış yaparsanız Find My Size / Virtual
Try-On / yapay zeka araması boş bir sohbet açar.

### Bottom sheet ne yapar

- **Genişlemiş ve tam yükseklikte açılır**: `onStart`, sheet görünümünün yüksekliğini `MATCH_PARENT`
  yapar, ardından `skipCollapsed = true` ve `STATE_EXPANDED` ayarlanır; böylece kısmi bir sürükleme
  asla yarım yükseklikte bir sohbet bırakamaz.
- **Kendi üst çubuğunun sahibidir.** `res/layout/fragment_chat_sheet.xml`, sohbetin üstüne bir
  sürükleme tutamacı ve sağda bir kapatma düğmesi koyar; yapılandırma da `showCloseButton = false`
  geçerek SDK'nın ikinci bir düğme çizmesini engeller. Bu eşleşme işin can alıcı noktasıdır: kapatma
  kontrolünü ana uygulama sağlıyorsa SDK'nınkini devre dışı bırakın, aksi hâlde kapatma imkânı iki
  ayrı yüzeye bölünür. iOS örneği aynı şeyi `Views/Chat/ChatPresenter.swift` içinde yapar.
- Sohbet alanını `android:nestedScrollingEnabled="true"` ile işaretler; bu, `BottomSheetBehavior`'ın
  o alanı kaydırılabilir içerik olarak görmesini ve dikey hareketlerine karışmamasını sağlar. Bu
  bayrak olmadan davranış, WebView üzerindeki her kaydırmayı yutar ve konuşma metni kaydırılamaz.
- Sürükleme tutamacıyla değil, sohbetin kendi kapatma düğmesi ve sistemin geri hareketiyle kapatılır.
- SDK'nın kendi kapatma düğmesi çalışmaya devam eder: `onCloseRequested` açık olan her overlay'i
  kapatır, ardından `dismiss()` çağırır.
- Analiz hata ayıklama overlay'i, sheet'in içinde sohbetin üzerinde, sürükleme tutamacının altında
  çizilir.
- Sheet, Material Components'e ihtiyaç duyar; bu yüzden `com.google.android.material` bir
  bağımlılıktır (`gradle/libs.versions.toml` → `implementation(libs.material)`) ve
  `res/values/themes.xml`, `Theme.ChatExample.ChatSheet` temasını tanımlar. SDK'nın kendisi Material
  gerektirmez — bu bir sunum tercihidir.

### Sohbeti kapatırken overlay'leri kapatın

`LoopsAIChatConfig.keepAliveEnabled` varsayılan olarak `true`'dur, yani sohbet WebView'i havuzlanır:
sohbeti kapatmak web çalışma zamanını **yeniden yüklemez** ve bir sonraki açılışı anlık yapan şey de
budur. Madalyonun diğer yüzü, çalışma zamanının bellekteki durumunun hayatta kalmasıdır — kullanıcının
açık bıraktığı Find My Size veya Virtual Try-On gibi tam ekran bir overlay dahil. Sohbeti yeniden
açtığınızda konuşmanın yerine o overlay'e düşersiniz.

Bu yüzden bir ana uygulama, çıkarken ve SDK fragment'i hâlâ bağlıyken çalışma zamanından overlay'leri
kapatmasını istemelidir. Her iki barındırıcı da `fragment.closeOverlays()` çağırır:

- **Sheet** — `super.onDismiss(...)` çağrısından önce `onDismiss(...)` içinden; bu, sürükleyerek
  kapatmayı, sistemin geri hareketini ve sheet'in dışına dokunmayı kapsar. Ayrıca SDK'nın kendi
  kapatma callback'i için doğrudan `onCloseRequested` içinden.
- **Activity** — `super.finish()` çağrısından önce `finish()` içinden. Geri hareketi ve
  `onCloseRequested` dahil olmak üzere her kapatma buradan geçer.

**Sıralama önemlidir:** fragment bir kez ayrıldıktan sonra çağrı sessiz bir no-op olur ve bayat
overlay bir sonraki açılışta geri gelir. Burada `keepAliveEnabled = false` seçeneğine başvurmayın —
amaç overlay durumunu sıfırlamak, sıcak çalışma zamanından vazgeçmek değil.

### Pencere inset'leri ana uygulamanın işidir

SDK, kendisine verdiğiniz konteyneri doldurur; kendi kendini inset'lemez. `compileSdk 35` (Android 15)
üzerinde uygulamanız istese de istemese de edge-to-edge olur; dolayısıyla inset'leri yok sayan bir
konteyner sohbeti **durum çubuğunun altına** çizer. Her iki barındırıcı da bunu, kendi biçimine uygun
deyimsel yolla ele alır:

- **Sheet** — `Theme.ChatExample.ChatSheet`, `Theme.Material3.Light.BottomSheetDialog` temasından
  türer; bu tema Material'ın edge-to-edge modunu kapalı bırakır, böylece `BottomSheetDialog` kendi
  kökünde `fitsSystemWindows` özelliğini korur ve sheet sistem çubuklarının içinde yerleşir. Durum
  çubuğunun altından başlamak zaten bir sheet'in bütün meselesidir. Aynı tema
  `android:windowSoftInputMode="adjustResize"` ayarını da yapar; böylece klavye, sohbet girişini
  örtmek yerine sheet'i küçültür.
- **Activity** — `ChatActivity`, (`MainActivity`'nin de yaptığı gibi) `enableEdgeToEdge()` çağırır ve
  fragment'i barındıran konteyneri bir `ViewCompat.setOnApplyWindowInsetsListener` üzerinden
  `systemBars() or ime()` okuyarak doldurur; böylece tek bir padding geçişi durum çubuğunu, gezinme
  çubuğunu ve klavyeyi birlikte kapsar.

Kendi barındırıcınızda bu ikisinden birini yapın. SDK'daki hiçbir şey bunu sizin yerinize yapmaz.

---

## SDK bağımlılığı

Kendi uygulamanıza kopyalamanız gereken yalnızca iki parça bağlantı var.

**`settings.gradle.kts`** — JitPack'i `dependencyResolutionManagement.repositories` içine ekleyin.
Buraya girmesi gerekir, `app/build.gradle.kts` içine değil: bu proje
`RepositoriesMode.FAIL_ON_PROJECT_REPOS` ayarını yapar ve bu da Gradle'ın modül düzeyindeki her
`repositories { }` bloğunu reddetmesine yol açar.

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

**`gradle/libs.versions.toml`** — koordinatın kendisi.

```toml
[versions]
loopsaiChat = "1.0.4"

[libraries]
loopsai-chat = { group = "com.github.loopsmartai", name = "loopsai-sdk-android", version.ref = "loopsaiChat" }
```

Ardından `app/build.gradle.kts` içinde `implementation(libs.loopsai.chat)`.

---

## Google Analytics (opsiyonel)

Bu örnek, SDK'nın kanonik analiz olaylarının GA4 `logEvent` çağrılarına nasıl eşlendiğini
görebilmeniz için referans bir Firebase Analytics iletim yolu içerir. Paketlenmiş gerçek bir Firebase
projesi yoktur — kendinizinkini sağlarsınız ya da bu bölümü tamamen atlarsınız.

### Olaylar nasıl akar

1. SDK, her kanonik olayı ana uygulamaya
   `LoopsAIChatListener.onAnalyticsEvent(fragment, event)` üzerinden sunar (hem
   `chat/ChatSheetFragment.kt` hem de `chat/ChatActivity.kt` içinde bağlanmıştır). Uygulamanın kendi
   ticaret olayları (`add_to_cart`, `begin_checkout`, `purchase`) aynı kanonik zarfla
   `data/AppState.kt` içinden yayılır.
2. Her iki yol da `GoogleAnalyticsForwarder`
   (`app/src/main/kotlin/com/loopsai/chatexample/analytics/GoogleAnalyticsForwarder.kt`) çağırır; bu
   sınıf kanonik yükü bir GA4 `Bundle`'ına eşler ve `FirebaseAnalytics.logEvent(...)` çağırır.
   `ecommerce.items`, `FirebaseAnalytics.Param.ITEMS` alanına eşlenir; GA4 iç içe değerleri
   reddettiği için yalnızca string ve sayı alanları iletilir.

### Sizin sağlamanız gerekenler

1. Bir Firebase projesi oluşturun ve paket adı bu projenin `applicationId` değeriyle eşleşen bir
   **Android** uygulaması kaydedin — `app/build.gradle.kts` içinde değiştirmediyseniz bu
   `com.loopsai.chatexample`'dır.
2. Gerçek `google-services.json` dosyasını indirip `app/` içine bırakın.
   `app/google-services.json.sample` dosyasını yalnızca şekil referansı olarak kullanın; gerçek dosya
   git tarafından yok sayılır ve asla commit edilmemelidir.
3. Başka bir şey yok. `com.google.gms.google-services` eklentisi **yalnızca
   `app/google-services.json` mevcutken** uygulanır; bu yüzden uygulama Firebase olmadan da sorunsuz
   derlenir ve çalışır — `GoogleAnalyticsForwarder` başlatılmış bir `FirebaseApp` göremez ve no-op
   olur.

---

## Kendi sürümünüzü yayınlarken notlar

- Yayınlamadan önce `app/build.gradle.kts` içindeki `applicationId` değerini değiştirin ve
  `google-services.json` dosyasını `package_name` alanı eşleşecek şekilde yeniden üretin. Bu örnek,
  paketlenen sample yapılandırmanın kutudan çıktığı gibi uyması için `com.loopsai.chatexample`
  değerini bilerek korur.
- Kendi release imzalama yapılandırmanızı ve R8/ProGuard kurallarınızı sağlayın — bu örnek bunların
  ikisini de içermez ve `release` yapılandırmasında `isMinifyEnabled = false`'dur.
- Bu örnekle birlikte bir başlatıcı ikonu gelmez: `<application>` hiçbir `android:icon` tanımlamaz,
  bu yüzden uygulama standart Android ikonuyla kurulur. Yayınlamadan önce kendi `mipmap`
  kaynaklarınızı ekleyin.
- Profile sekmesindeki EN/TR çipleri yalnızca SDK'nın `locale` parametresini yönlendirir. Buradaki
  ana uygulama arayüzü yalnızca İngilizcedir — `app/src/main/res` hiçbir yerelleştirilmiş metin
  içermez — dolayısıyla anahtarı değiştirdiğinizde mağaza arayüzü değişmez. iOS örneği kendi
  arayüzünü yerelleştirir.
- Katalog TRY cinsinden fiyatlandırılmıştır. Başka bir para birimine ihtiyacınız varsa
  `catalog.json` dosyasını ve `data/AppState.kt` içindeki `"TRY"` fallback'lerini değiştirin.
