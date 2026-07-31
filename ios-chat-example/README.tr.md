<div align="center">

# Loops AI Chat SDK — iOS Örneği

**AURA — Loops AI Chat SDK'sini uçtan uca barındıran bir Swift + SwiftUI demo mağazası**

[![iOS](https://img.shields.io/badge/iOS-26.0%2B-000000?logo=apple&logoColor=white)](https://developer.apple.com/ios/)
[![Swift](https://img.shields.io/badge/Swift-SwiftUI-F05138?logo=swift&logoColor=white)](https://developer.apple.com/xcode/swiftui/)
[![Xcode](https://img.shields.io/badge/Xcode-26.4%2B-147EFB?logo=xcode&logoColor=white)](https://developer.apple.com/xcode/)
[![Chat SDK](https://img.shields.io/badge/Chat%20SDK-1.0.2-1F6FEB)](https://github.com/loopsmartai/loopsai-sdk-ios)
[![Docs](https://img.shields.io/badge/Docs-loopsai.com-6E56CF)](https://test-docs.loopsai.com/tr/docs/integrations/sdks/ios)

[English](./README.md) · **[Türkçe](./README.tr.md)**

</div>

Loops AI Chat SDK'sini uçtan uca barındıran bir SwiftUI demo mağazası ("AURA"): katalogda gezinin,
bir ürün sayfası açın ve sanal denemeyi, beden rehberliğini, ürün sorularını ve yapay zeka ürün
aramasını SDK üzerinden çalıştırın — üstüne SDK'nın yaydığı her analiz olayını gösteren canlı bir
panel.

Elle doldurduğunuz tek değer, `LoopsConfig.plist.template` dosyasının kendi kopyanızdaki `AGENT_ID`
değeridir — bkz. [Yapılandırma dosyası](#yapılandırma-dosyası). Hiçbir Swift kaynak dosyasını
düzenlemeniz gerekmez. `GoogleService-Info.plist.sample` içindeki `YOUR_` token'ları yalnızca bir
şekil referansıdır — o dosyanın tamamını Firebase'in ürettiğiyle değiştirirsiniz, asla
düzenlemezsiniz.

<details>
<summary><strong>İçindekiler</strong></summary>

- [Ön koşullar — ÖNCE OKUYUN](#ön-koşullar--önce-okuyun)
- [Kurulum](#kurulum)
- [Yapılandırma dosyası](#yapılandırma-dosyası)
- [Ürünlerinizi kaydedin](#ürünlerinizi-kaydedin)
- [Bu örneğin gösterdikleri](#bu-örneğin-gösterdikleri)
  - [Sohbeti kapatırken overlay'leri kapatın](#sohbeti-kapatırken-overlayleri-kapatın)
- [SDK'yı kendi uygulamanıza eklemek](#sdkyı-kendi-uygulamanıza-eklemek)
- [Google Analytics (opsiyonel)](#google-analytics-opsiyonel)
  - [Olaylar nasıl akar](#olaylar-nasıl-akar)
  - [Sizin sağlamanız gerekenler](#sizin-sağlamanız-gerekenler)
- [Notlar](#notlar)

</details>

---

## Ön koşullar — ÖNCE OKUYUN

**Bu proje Xcode 26.4 veya üstünü gerektirir ve iOS 26.0+ üzerinde çalışır.**

Daha eski bir Xcode'da açılmaz ve derlenmez. Bu pazarlığa açık değildir ve bir hata da değildir:

- Proje dosyası `objectVersion 77`'dir; daha eski Xcode sürümleri bunu okuyamaz.
- Uygulama yalnızca iOS 26'da bulunan API'leri kullanır: `Chat Example/Views/Components/ChatFAB.swift`
  ve `Chat Example/Views/Debug/AnalyticsOverlayView.swift` içindeki `.glassEffect`, ayrıca
  `Chat Example/Views/RootTabView.swift` içindeki `Tab(_:systemImage:)` builder'ı.
- `IPHONEOS_DEPLOYMENT_TARGET` değeri `26.0`'dır.

**iOS 26 alt sınırı SDK'dan değil, bu örnek uygulamadan gelir.** Loops AI Chat SDK'nın kendisi iOS 15
ve sonrasını destekler. Daha düşük bir deployment target'a sahip bir uygulamaya entegre ediyorsanız,
bu örneği bağlantı şeması için okuyun ve iOS 26'ya özgü arayüz süslemelerini yok sayın.

Ayrıca şunlara ihtiyacınız var:

| Gereksinim | Ayrıntılar |
| :-- | :-- |
| Apple Developer hesabı | Cihaza kurmak için ücretsiz bir kişisel takım yeterlidir — örnek, provizyon gerektiren hiçbir capability ile gelmez. Ücretli bir takım yalnızca Universal Links'i (adım 5) açarsanız ya da uygulamayı dağıtırsanız gerekir. |
| Loops AI aracı kimliği | [platform.loopsai.com](https://platform.loopsai.com/sign-in) adresinden giriş yapın (ya da [kayıt olun](https://platform.loopsai.com/sign-up)) ve kimliği Configurator'dan kopyalayın. Adım adım anlatım için [Aracı kimliği (agent id) edinme](../README.tr.md#aracı-kimliği-agent-id-edinme) bölümüne bakın. |

---

## Kurulum

1. **Projeyi açın.**

   ```sh
   open "ios-chat-example/Chat Example.xcodeproj"
   ```

   Yolu tırnak içine alın — dizin adı bir boşluk içerir. İlk açılışta Xcode iki uzak Swift paketini
   çözer:

   - `loopsai-sdk-ios`, `1.0.2` sürümüne sabitlenmiş (Up to Next Major Version)
   - `firebase-ios-sdk`, 11.x

   Hiçbir şeyin yerel bir kopyasına ihtiyaç yoktur. İkisi de
   `Chat Example.xcodeproj/project.xcworkspace/xcshareddata/swiftpm/Package.resolved` içinde
   sabitlenmiştir.

2. **İmzalama takımınızı seçin.** `Loops AI Showcase` hedefi → Signing & Capabilities → Team.
   `DEVELOPMENT_TEAM`, hem proje hem hedef düzeyinde, Debug ve Release'de **boş** gelir; böylece
   hiçbir şey bir başkasının Apple Developer hesabına önceden bağlı değildir.

3. **Bundle identifier'ı değiştirin.** `PRODUCT_BUNDLE_IDENTIFIER` değerini
   (`com.example.loopsaichatexample`) **hem** Debug **hem de** Release'de kendi ters-DNS
   tanımlayıcınızla değiştirin. Apple bundle id'leri geliştirici takımları arasında küresel olarak
   benzersizdir, bu yüzden siz bunu yapana kadar otomatik imzalama başarısız olur.

4. **Aracı kimliğinizi ayarlayın.** Commit edilmiş şablonu uygulama klasörüne kopyalayın ve
   `AGENT_ID` alanını [Loops AI panosundaki](https://platform.loopsai.com/sign-in) Configurator'dan
   aldığınız aracı kimliğiyle doldurun:

   ```sh
   cd ios-chat-example
   cp LoopsConfig.plist.template "Chat Example/LoopsConfig.plist"
   ```

   Ardından `Chat Example/LoopsConfig.plist` dosyasını açın ve `YOUR_AGENT_ID` değerini kendinizinkiyle
   değiştirin. İhtiyacınız yoksa diğer anahtarları boş bırakın.

   Xcode projesinde hiçbir değişiklik gerekmez. `Chat Example/` senkronize bir klasör grubudur, bu
   yüzden Xcode yeni dosyayı kendiliğinden bir uygulama kaynağı olarak alır — tıpkı
   `GoogleService-Info.plist` gibi. Sizin kopyanız git tarafından yok sayılır.

   SDK'nın ihtiyaç duyduğu tek şey bu değerdir — organizasyon, etkin akışlar (deneme, beden, arama)
   ve sohbet teması bu değerden sunucu tarafında çözülür.

5. **Universal Links — isteğe bağlı, varsayılan olarak kapalı.** Derin bağlantı *ayrıştırması* bağlı
   olarak gelir (`Chat Example/Loops/DeepLink.swift`, `Chat Example/LoopsAIShowcaseApp.swift` içinde
   ele alınır), ancak uygulama **hiçbir entitlements dosyası ve Associated Domains capability'si
   olmadan** gelir; dolayısıyla henüz hiçbir şey içeri yönlenmez. Bu bilinçli bir tercihtir:
   Associated Domains, ücretsiz kişisel Apple Developer takımlarının kullanamadığı, provizyon
   gerektiren bir capability'dir ve varsayılan olarak açık olması, örneği değerlendiren herkes için
   cihaza kurulumu bozardı.

   Açmak için **ücretli** bir Apple Developer takımına ve kontrolünüzdeki bir alan adına ihtiyacınız
   var:

   1. `Loops AI Showcase` hedefi → Signing & Capabilities → **+ Capability** → **Associated
      Domains** ve `applinks:your-domain.example` ekleyin. Xcode entitlements dosyasını oluşturur ve
      `CODE_SIGN_ENTITLEMENTS` ayarını sizin yerinize bağlar.
   2. O alan adında, uygulama kimliğiniz için bir `apple-app-site-association` dosyası barındırın.

   Ayrıştırıcı, yolun son parçasını paketlenmiş katalogla eşleştirir — bir ürün kodu ya da ürün
   adının slug hâli — ve uygulamanın kendi ürün sayfasını açar. Hiçbir ürüne karşılık gelmeyen bir
   bağlantı ise sohbeti açar:

   ```
   https://<your-domain>/products/<PRODUCT_CODE>
   https://<your-domain>/products/<product-name-slug>
   ```

   Aynı işleyici `.onOpenURL` üzerine de bağlıdır; bu da özel URL şemalarını kapsar. Bu örnek hiçbir
   `CFBundleURLTypes` girdisi kaydetmez, dolayısıyla o yol geldiği hâliyle hiç tetiklenmez — özel bir
   şema istiyorsanız kendi `Info.plist` dosyanıza bir girdi ekleyin.

6. **Derleyip çalıştırın**: bir iOS 26 simülatöründe ya da cihazda.

---

## Yapılandırma dosyası

Tüm Loops AI ayarları tek bir property list içinde yaşar ve çalışma zamanında `Bundle.main`
üzerinden `Chat Example/Loops/LoopsConfig.swift` tarafından okunur. O enum, uygulama kodunun
yapılandırmayı okuduğu tek yerdir.

| Anahtar | Anlamı |
| :-- | :-- |
| `AGENT_ID` | Loops AI aracı kimliğiniz. Profile → Loops AI Agent → Agent ID altında görünür. |
| `CHAT_HOST_URL` | Üretim (`chat.loopsai.com`) için **boş** bırakın. SDK'yı yerinde (on-premise) bir sohbet host'una yönlendirmek için bir `http://` veya `https://` origin'i girin. |
| `ANALYTICS_SINK_URL` | Opsiyonel birinci taraf analiz alma (ingest) uç noktası. Varsayılan olarak boştur. |

Her iki URL anahtarı da yalnızca `http` ve `https` origin'lerini kabul eder. Başka her şey — çıplak
bir host adı, kalmış bir placeholder, yalnızca boşluktan oluşan bir değer — ayarlanmamış kabul edilir
ve bozuk bir origin üretmek yerine sessizce üretime geri döner. Eksik bir anahtar için de aynısı
geçerlidir; dolayısıyla şablonun yalnızca `AGENT_ID` doldurulmuş bir kopyası tam olarak varsayılan
gibi davranır.

`CHAT_HOST_URL`, Profile → Environment altındaki seçicinin **Custom host** hedefini doldurur. O
seçicide iki girdi vardır — `Production` (`chat.loopsai.com`) ve `Custom host` — ve altındaki
Endpoint satırı, seçili hedefin çözüldüğü origin'i gösterir. `CHAT_HOST_URL` geçerli bir origin
içeriyorsa uygulama `Custom host`'u, aksi hâlde `Production`'ı önceden seçer; geçiş anlıktır ve bir
sonraki sohbet açılışına uygulanır. `CHAT_HOST_URL` boşken `Custom host`'un kullanacağı bir origin
olmaz ve SDK'ya üretim olarak verilir.

**İki dosya nerede duruyor ve neden.** Commit edilmiş `LoopsConfig.plist.template`, örnek kökünde,
`Chat Example/` klasörünün bir seviye **üstünde** durur. O klasörün içindeki her şey senkronize bir
gruptur ve otomatik olarak uygulama paketine kopyalanır; şablonu dışarıda tutmak, bir
`YOUR_AGENT_ID` placeholder'ının derlenmiş bir uygulamada asla yer alamayacağını garanti eder. Bu,
`GoogleService-Info.plist.sample` ile aynı yerleşimdir ve nedeni de aynıdır. İki son ek farklı şeyler
anlatır: `.template` **kopyalanıp elle doldurulur**, `.sample` ise asla düzenlenmeyen, bütünüyle
sağlayıcı tarafından üretilmiş bir dosyayla değiştirdiğiniz bir şekil referansıdır.

**Proje o dosya olmadan da derlenir.** Yeni bir klonda yalnızca şablon vardır ve
`Chat Example.xcodeproj` içinde `LoopsConfig.plist` dosyasına yapılan hiçbir referans yoktur; bu
yüzden proje olduğu gibi açılır ve derlenir. Çalışma zamanında arama basitçe bir şey bulamaz: aracı
kimliği düz `YOUR_AGENT_ID` değerine düşer (Profile → Agent ID altında görülebilir), ortam üretimde
kalır ve analiz sink'i no-op olarak kalır. Mağaza, ürün detayı, arama, sepet, tema ve Captured Events
paneli çalışır; her sohbet yüzeyi ise yüklenemez, çünkü sohbet URL'si
`https://chat.loopsai.com/YOUR_AGENT_ID` adresine çözülür. Örneğin bugün gönderdiği davranış budur —
eksik bir yapılandırma dosyası asla bir derleme hatası ya da çökme değildir.

Plist paketlenmiş bir kaynak olduğu için bir sonraki derlemede yeniden kopyalanır; dolayısıyla onu
düzenlemek yalnızca yeniden derleme gerektirir, projeyi yeniden yüklemeyi değil.

---

## Ürünlerinizi kaydedin

Deneme, beden, "bu ürün hakkında sor" ve yapay zeka ürün araması yalnızca Loops AI platformunda
**sizin ajanınız için kayıtlı** ürün kodlarında sonuç verir.

Paketlenen 56 ürünlük AURA kataloğu (`Chat Example/Catalog/catalog.json`), siz o kodları ajanınız
için kaydedene ya da kataloğu kendi ürünlerinizle değiştirene kadar yalnızca gösterim amaçlıdır.

`Chat Example/Model/Product.swift` → `sdkProductContext`, SDK'nın beklediği tam `[String: String]`
yapısıdır:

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

`productCode`, platformun eşleştirme yaptığı alandır. Geri kalanı asistan için gösterim bağlamıdır.

> ⚠️ **Kendi uygulamanızda `image`, herkese açık şekilde erişilebilir mutlak bir `https://` URL'si
> olmalıdır.** Paketlenen demo katalog, `baseImageUrl` değerini cihaz üzerindeki bir asset yolu
> (`/catalog/images/<code>.jpg`) olarak tutar; bu, yerel mağazayı çizmek için sorun değildir ama
> sohbet çalışma zamanı tarafından çekilemez, dolayısıyla asistanın alıntıladığı ürün kartı görselsiz
> görünür. Kendi kataloğunuzu taktığınızda `baseImageUrl` içine gerçek, barındırılan bir URL koyun —
> ya da hiç görseliniz yoksa `image` anahtarını tamamen çıkarın.

---

## Bu örneğin gösterdikleri

| Uygulama davranışı | SDK yüzeyi |
| :-- | :-- |
| Asistanı aç (FAB) | `LoopsAIChatViewController`'ı bir `.sheet` içinde sun |
| Virtual Try-On (PDP) | `startVirtualTryOn(product:)` |
| Find My Size | `suggestSize()` |
| Bu ürün hakkında sor | `quoteProduct(product:)` |
| Yapay zeka ürün araması | `startFresh: true` ile `openWithSearch(_:productsOnly: true)` |
| Ürün bağlamı | `loopsAIChatDidBecomeReady` içinde `updateContext(_:)` |
| Kapatma / URL açma | `loopsAIChatDidRequestClose`, `loopsAIChat(_:didRequestOpenURL:)` → katalog bağlantıları için kendi ürün sayfanız, aksi hâlde `presentInAppBrowser(url:)` |
| Gelen SDK analizleri | `loopsAIChat(_:didEmitAnalyticsEvent:)` → uygulama içi kayıt + GA4 |
| Giden ana uygulama analizleri | `LoopsAnalyticsDispatcher(sink:customer:)` + `LoopsAnalyticsEvent(event:params:context:)` |
| Sıfırlama | `LoopsAIChat.resetAllData()` |
| Universal Links (isteğe bağlı, bkz. adım 5) | `DeepLink` → native ürün sayfası |

**Önce `Chat Example/Loops/LoopsChatContainer.swift` dosyasını okuyun.** Entegrasyonun tamamı odur:
`UIViewControllerRepresentable` sarmalayıcısı, `LoopsAIChatDelegate` uyumu ve köprü hazır olduğunda
bir kez tetiklenen niyet (intent).

Ardından sunum için `Chat Example/Views/Chat/ChatPresenter.swift` dosyasını okuyun. Sohbet,
`.presentationDetents([.large])` ile bir sheet içinde gösterilir ve sheet'in kendi başlığı kapatma
düğmesini tutamağın yanında tutar; bu yüzden yapılandırma `showCloseButton: false` ayarlar — tek bir
kapatma imkânı, tıpkı Android örneğinin bottom sheet'i gibi. SDK'yı kendi başlığınız olmadan
sunuyorsanız kapatma düğmesini yeniden açın.

### Sohbeti kapatırken overlay'leri kapatın

`LoopsAIChatConfig.keepAliveEnabled` varsayılan olarak `true`'dur, yani sohbet WebView'i havuzlanır:
sheet'i kapatmak web çalışma zamanını **yeniden yüklemez** ve bir sonraki açılışı anlık yapan şey de
budur. Madalyonun diğer yüzü, çalışma zamanının bellekteki durumunun hayatta kalmasıdır —
kullanıcının açık bıraktığı Find My Size veya Virtual Try-On gibi tam ekran bir overlay dahil.
Sohbeti yeniden açtığınızda konuşmanın yerine o overlay'e düşersiniz.

Bu yüzden bir ana uygulama, çıkarken ve controller hâlâ hayattayken çalışma zamanından overlay'leri
kapatmasını istemelidir. Bu örnek bunu `Chat Example/Loops/LoopsChatContainer.swift` içinde yapar:
`loopsAIChatDidRequestClose`, kapatmadan önce `closeOverlays()` çağırır ve dosyanın sonundaki küçük
`LoopsAIChatViewController` alt sınıfı bunu `willMove(toParent:)` ve `viewDidDisappear(_:)`
içinden — `super`'dan önce, ki SDK motorunu havuza tam orada geri verir — son çare olarak da
`deinit` içinden çağırır. Bu, etkileşimli kaydırarak kapatmayı ve SDK'nın kendi kapatma callback'ini
kapsar. **Sıralama önemlidir:** controller bir kez yıkıldıktan sonra çağrı sessiz bir no-op olur ve
bayat overlay bir sonraki açılışta geri gelir. Burada `keepAliveEnabled: false` seçeneğine
başvurmayın — amaç overlay durumunu sıfırlamak, sıcak çalışma zamanından vazgeçmek değil.

---

## SDK'yı kendi uygulamanıza eklemek

Xcode'da: **File → Add Package Dependencies…**, ardından şunu girin

```
https://github.com/loopsmartai/loopsai-sdk-ios
```

**Up to Next Major Version** seçeneğini `1.0.2`'den başlayacak şekilde seçin ve `LoopsAIChatSDK`
kütüphane ürününü uygulama hedefinize ekleyin. Sonra `import LoopsAIChatSDK`.

---

## Google Analytics (opsiyonel)

Bu örnek, SDK'nın kanonik analiz olaylarının GA4 `logEvent` çağrılarına nasıl eşlendiğini
görebilmeniz için referans bir Firebase Analytics iletim yolu içerir. Paketlenmiş gerçek bir Firebase
projesi yoktur — kendinizinkini sağlarsınız.

### Olaylar nasıl akar

1. SDK her kanonik olayı ana uygulamaya sunar: köprü üzerinden aktarılan olaylar
   `LoopsAIChatDelegate.loopsAIChat(_:didEmitAnalyticsEvent:)` ile gelir, uygulamanın kendi ticaret
   olayları (`add_to_cart`, `begin_checkout`, `purchase`) ise `LoopsAnalyticsDispatcher` üzerindeki
   bir `BlockAnalyticsAdapter` üzerinden beslenir.
2. Her iki yol da `Chat Example/Loops/GoogleAnalyticsForwarder.swift` içindeki
   `GoogleAnalyticsForwarder.forward(event)` çağırır; bu, kanonik yükü GA4 parametrelerine eşler ve
   `Analytics.logEvent(event.event, parameters:)` çağırır. `ecommerce.items`, GA4
   `AnalyticsParameterItems` dizisine eşlenir; GA4 iç içe değerleri reddettiği için yalnızca string
   ve sayı alanları iletilir.

### Sizin sağlamanız gerekenler

1. Bir Firebase projesi oluşturun ve **kendi** bundle id'nizi kullanarak bir iOS uygulaması
   kaydedin — yukarıdaki 3. adımda belirlediğiniz id'yi, `com.example.loopsaichatexample`'ı değil.
2. Gerçek `GoogleService-Info.plist` dosyasını indirip `Chat Example/` içine bırakın. Referans
   `GoogleService-Info.plist.sample` bir seviye yukarıda, örnek kökünde durur; böylece placeholder
   dosya asla uygulama paketine kopyalanmaz — beklenen anahtar kümesini `YOUR_` placeholder'larıyla
   gösterir ve gerçek hiçbir kimlik bilgisi içermez. Onu yeniden adlandırmayın ya da elle
   düzenlemeyin; Firebase'in ürettiği dosyayı kullanın. Gerçek dosyanız git tarafından yok sayılır,
   dolayısıyla kimlik bilgileri asla versiyon kontrolüne düşmez.
3. Başka bir şey yok — `firebase-ios-sdk` içindeki `FirebaseAnalytics` ürünü Xcode projesine zaten
   bağlanmıştır.

Gerçek bir `GoogleService-Info.plist` olmadan da uygulama çalışır: `GoogleAnalyticsForwarder` eksik
yapılandırmayı fark eder ve no-op olur, `FirebaseApp.configure()` atlanır ve Captured Events paneli
(Profile → Developer Settings → Captured events) çalışmaya devam eder.

Native iletim yalnızca SDK'nın kanonik olay kütüğünü kapsar. İletici, SDK'nın yaydıklarının ötesinde
olay uydurmaz ya da genişletmez.

---

## Notlar

- **Paketlenen kaynaklar düzdür.** Proje senkronize bir klasör grubu kullanır; bu yüzden
  `Catalog/catalog.json` ve `Catalog/images/*.jpg` paket köküne düzleştirilir ve çıplak dosya adıyla
  aranır. O klasörleri yeniden düzenlemek ya da onları mavi klasör referansı olarak yeniden eklemek,
  sessizce placeholder görsellere ve açılışta bir `catalog.json not found` hatasına yol açar.
- **Yerelleştirme** İngilizce ve Türkçe ile gelir (`Chat Example/Localizable.xcstrings`) ve Profile
  sekmesinde uygulama içi bir dil seçicisi bulunur. Fiyatlar ve analizler TRY'ye sabitlenmiştir.
- **Ödeme simüle edilmiştir.** Hiçbir tahsilat yapılmaz, ancak sentetik bir işlem kimliğiyle gerçek
  kanonik `begin_checkout` ve `purchase` olayları yayılır; böylece tüm ticaret hunisi Captured Events
  panelinde ve GA4'te görünür.
- **Birinci taraf analiz sink'i (`ANALYTICS_SINK_URL`).**
  `Chat Example/Loops/LoopsConfig.swift`, `LoopsConfig.plist` içindeki `ANALYTICS_SINK_URL`
  anahtarından okunan ve `Chat Example/Data/AppState.swift` içinde `LoopsAnalyticsDispatcher`'ın
  `sink:` değeri olarak tüketilen opsiyonel bir `analyticsSinkURL` sunar. Varsayılan olarak boştur,
  yani birinci taraf sink no-op'tur — hiçbir yere hiçbir şey gönderilmez ve GA4 iletimi ile Captured
  Events paneli bundan etkilenmez. Yalnızca kanonik olayların bir kopyasının sizin işlettiğiniz bir
  arka uca teslim edilmesini istiyorsanız burayı kendi ingest uç noktanızla doldurun; Loops AI
  tarafından barındırılan bir uç noktaya ihtiyacınız varsa
  [loopsai.com/contact-us](https://loopsai.com/contact-us) adresinden bize ulaşın. Bu alan bu
  örneklerde yalnızca iOS'a özgüdür; Android örneğinde bir karşılığı yoktur.
