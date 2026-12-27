# 🌾 Çiftlik Pazarı

<p align="center">
  <img src="docs/icon.png" width="156" alt="Çiftlik Pazarı İkon" />
</p>

**Çiftlik Pazarı**, sevilen mobil oyun reklamlarındaki rahatlatıcı **Arcade Idle / Çiftlik & Pazar Tycoon** deneyimini eksiksiz, reklamsız ve akıcı bir Android oyununa dönüştüren **Saf Kotlin** mobil projesidir.

---

## 🎮 Özellikler

- **Tek Parmak Dinamik Joystick:** Parmağını ekranın herhangi bir yerine koyup sürükleyerek izometrik 2.5D çiftlikte akıcı şekilde gezin.
- **Sıfır Karmaşa, Otomatik Etkileşim:** Yaklaşınca ürünleri kollarında üst üste diz (fiziksel yaylanmalı istif), tezgaha bırak, parlayan mavi **`SATIŞ`** alanında müşterilere sat, banknot destelerini mıknatıs gibi topla!
- **6 Aşamalı Üretim Zinciri:**
  - 🥚 **Tavuk Kümesi** → Yumurta Kolisi
  - 🌾 **Buğday Tarlası** → Buğday Demeti
  - 🥛 **İnek Merası** → Süt Şişesi
  - 🍞 **Köy Fırını** → Buğday → Taze Ekmek
  - 🧀 **Peynir Mandırası** → Süt → Köy Peyniri
  - 🎂 **Çiftlik Pastanesi** → Yumurta + Süt → Çiftlik Keki
- **Otomasyon (AI İşçiler & Mini Traktör):**
  - 👷 **Ali & Zeynep (Toplayıcı İşçiler):** İstasyonlardan ürünleri toplayıp makinelere ve tezgaha otomatik taşır.
  - 👩‍💼 **Ayşe (Kasiyer):** `SATIŞ` alanında sabit durarak sen çiftliği yönetirken müşterilere satış yapar.
  - 🚜 **Mini Traktör:** Tarla ve meralar arasında dolaşıp yüksek kapasiteyle hasat yapar.
- **Yükseltme Dükkanı:** Yürüme hızı, taşıma kapasitesi, üretim hızı, pazar fiyatları, işçi/traktör verimliliği ve kasa mıknatısı yükseltmeleri.
- **VIP Müşteriler & Bereket Modu:** Altın taçlı VIP müşteriler **3x ödeme + konfeti** bırakır; peş peşe satışlar **🔥 Bereket Modu (x2 Kazanç)** açar.
- **Çevrimdışı Kazanç & Otomatik Kayıt:** Oyunu kapatıp döndüğünde biriken gelirini topla.
- **Karakter Seçimi, Ses & Titreşim:** Kızıl saçlı çiftçi **Elif** veya hasır şapkalı çiftçi **Kerem** arasında ayarlardan anında geçiş yap; prosedürel ses efektleri ve dokunsal titreşimi istediğin gibi yönet.

---

## 🎨 Görsel Konsept

<p align="center">
  <img src="docs/concept.jpg" width="320" alt="Çiftlik Pazarı Konsept" />
</p>

---

## 🛠️ Teknik Mimari

- **Dil:** %100 Kotlin (Android SDK 35, `minSdk 26`)
- **Oyun Motoru:** Harici motor bağımlılığı olmadan özel 60 FPS `SurfaceView` + 2.5D İzometrik Y-sıralı (`depthKey`) Canvas çizim motoru
- **Ses Motoru:** `AudioTrack` tabanlı prosedürel dalga sentezleyici (sıfır harici ses dosyası)
- **Kayıt Sistemi:** `SharedPreferences` + JSON otomatik kayıt ve çevrimdışı kazanç hesabı

### Paket Yapısı

```text
app/src/main/java/com/ciftlikpazari/game/
├── MainActivity.kt              # Ana ekran, HUD, yükseltme/ayar/çevrimdışı panelleri
├── data/SaveManager.kt          # JSON otomatik kayıt & çevrimdışı gelir
├── engine/                      # IsoCamera, GameLoopView, SoundEngine, HapticEngine, ParticleSystem
├── model/                       # GameModels, EconomyConfig, FarmWorld
├── simulation/                  # GameSimulation, WorkerAI, CustomerAI
└── render/                      # FarmRenderer, WorldSprites, CharacterRenderer, HudRenderer
```

---

## 🚀 Derleme ve Kurulum

### Android Studio ile
1. Bu repoyu klonlayın:
   ```bash
   git clone https://github.com/baydemirel52-alt/ciftlik-pazari.git
   ```
2. Android Studio'da projeyi açın ve cihazınıza/emülatörünüze **Run** ile kurun.

### Komut Satırı (Gradle) ile APK Derleme
```bash
./gradlew testDebugUnitTest assembleDebug
```
Oluşan APK dosyası şu konumda yer alır:
`app/build/outputs/apk/debug/app-debug.apk`
