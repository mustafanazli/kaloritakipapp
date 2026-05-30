<div align="center">

# 🥗 KaloriTakip

## 📖 Proje Açıklaması

**KaloriTakip**, kullanıcıların günlük kalori alımını, makro besin değerlerini, su tüketimini ve fiziksel aktivitelerini kolayca yönetmelerine olanak tanıyan kapsamlı bir Android mobil uygulamasıdır.

Uygulama; kullanıcının yaş, boy, kilo, cinsiyet ve aktivite seviyesine göre **Mifflin-St Jeor formülüyle** kişiselleştirilmiş kalori hedefi hesaplar. **Google Gemini 1.5 Flash** yapay zekâsıyla kamera üzerinden yemek tanıma, **FatSecret API** entegrasyonuyla Türkçe yemek veritabanı araması, aralıklı oruç zamanlayıcısı ve cihazın yerleşik adım sensörüyle doğrudan entegrasyon sunmaktadır.

> Proje, Nesne Yönelimli Programlama (NYP) dersi kapsamında soyut sınıflar, kalıtım, arayüzler (interface) ve özel istisnalar (custom exception) gibi OOP prensipleri gözetilerek geliştirilmiştir.

---

## ✨ Özellikler

| # | Özellik | Açıklama |
|---|---------|----------|
| 🔐 | **Kullanıcı Sistemi** | E-posta doğrulamalı kayıt, giriş ve şifre sıfırlama |
| 🧮 | **Kalori Hedefi** | Mifflin-St Jeor + aktivite çarpanı ile kişisel TDEE hesaplama |
| 🍽️ | **Öğün Takibi** | Kahvaltı, öğle, akşam ve atıştırmalık bazında kalori & makro takibi |
| 🤖 | **AI Yemek Tanıma** | Kamera ile çekilen fotoğrafı Gemini AI analiz eder ve besin değerlerini döndürür |
| 🔍 | **Yemek Arama** | FatSecret API ile Türkçe 1M+ yemek veritabanı araması |
| 💪 | **Aktivite Günlüğü** | 9 farklı spor türü, dakika bazlı otomatik kalori hesaplama |
| 👣 | **Adımsayar** | Cihaz sensörü ile gerçek zamanlı adım ve yakılan kalori takibi |
| 💧 | **Su Takipçisi** | Kiloya göre hedef (35 ml/kg), bardak bazlı görsel takip |
| 🌙 | **Aralıklı Oruç** | 16:8 protokolü için geri sayım zamanlayıcısı |
| 📅 | **Geçmiş Görünümü** | Takvim üzerinden geçmiş günlerin tüm verilerine erişim |
| 👤 | **Profil Yönetimi** | Kişisel bilgileri düzenleme, hesap çıkışı |

---

## 🛠️ Kullanılan Teknolojiler

### Dil & Platform

| Teknoloji | Versiyon | Kullanım Amacı |
|-----------|----------|----------------|
| **Java** | 11+ | Ana geliştirme dili; OOP prensipleri (abstract class, interface, exception) |
| **Android SDK** | Min 24 / Target 36 | Mobil uygulama altyapısı, Material3 tema sistemi |
| **Gradle** | 8.x | Bağımlılık yönetimi ve derleme sistemi |

### Veritabanı & Depolama

| Teknoloji | Kullanım Amacı |
|-----------|----------------|
| **SQLite** (SQLiteOpenHelper) | Kullanıcı bilgileri ve günlük kayıtlar için yerel veritabanı |
| **SharedPreferences** | Oturum verisi, anlık günlük kalori durumu |

### Harici API'ler & Kütüphaneler

| Teknoloji | Kullanım Amacı |
|-----------|----------------|
| **Google Gemini 1.5 Flash** | Yemek fotoğrafı analizi — JSON formatında kalori & makro döndürür |
| **FatSecret Platform API** | OAuth2 ile kimlik doğrulamalı Türkçe yemek veritabanı araması |
| **EmailJS** | Kayıt ve şifre sıfırlama için e-posta doğrulama kodu gönderimi |
| **Volley** | HTTP ağ istekleri ve JSON parsing |
| **Android SensorManager** | `TYPE_STEP_COUNTER` sensörü ile adım takibi |

### OOP Tasarımı

```
IReportable          (interface)
Consumable           (abstract class)  ──── InvalidCalorieException
   ├── Food          (class)
   └── Beverage      (class)
DatabaseHelper       (extends SQLiteOpenHelper)
```

---

## ⚙️ Kurulum Adımları

### Gereksinimler

- [x] **Android Studio** Hedgehog (2023.1.1) veya üzeri
- [x] **JDK 11** veya üzeri
- [x] **Android SDK** (API 24–36) yüklü
- [x] **İnternet bağlantısı** (API çağrıları için)
- [x] **Git** (isteğe bağlı, klonlama için)

---

### 1. Projeyi İndirin

**Git ile:**
```bash
git clone https://github.com/mustafanazli/kaloritakipapp.git
cd kaloritakipapp
```

**Ya da ZIP olarak:**
> GitHub üzerinden `Code → Download ZIP` seçeneğini kullanarak indirin ve bir klasöre çıkartın.

---

### 2. Android Studio'da Açın

```
Android Studio → File → Open → kaloritakipapp klasörünü seçin → OK
```

> Android Studio, `build.gradle` dosyasını otomatik algılar ve Gradle senkronizasyonunu başlatır.

---

### 3. Gradle Senkronizasyonunu Bekleyin

Bağımlılıklar otomatik indirilir. Sağ alt köşede **"Gradle sync finished"** mesajı görünene kadar bekleyin.

Hata alırsanız:
```
File → Invalidate Caches / Restart → Invalidate and Restart
```

---

### 4. SDK Yolunu Kontrol Edin

```
File → Project Structure → SDK Location
```

`local.properties` dosyasındaki `sdk.dir` yolunun sisteminizle eşleştiğinden emin olun.

---

## 🚀 Çalıştırma Talimatları

### Emülatörde Çalıştırma

1. **AVD Oluşturun:**
   ```
   Tools → Device Manager → Create Virtual Device
   ```
   - Cihaz: Pixel 6 veya üzeri (önerilir)
   - API: 26 veya üzeri seçin

2. **Emülatörü başlatın** (yeşil oynat ikonu)

3. **Çalıştırın:**
   ```
   Run → Run 'app'   veya   Shift + F10
   ```

> **Not:** Adım sayar özelliği emülatörde çalışmaz; fiziksel cihaz önerilir.

---

### Fiziksel Cihazda Çalıştırma

1. Android cihazınızda **Geliştirici Seçeneklerini** açın:
   ```
   Ayarlar → Telefon Hakkında → Derleme Numarası (7 kez dokun)
   ```

2. **USB Hata Ayıklama** modunu etkinleştirin:
   ```
   Geliştirici Seçenekleri → USB Hata Ayıklama → Açık
   ```

3. Cihazı USB ile bağlayın; Android Studio'da cihazınızı seçin ve **▶ Run** butonuna tıklayın.

---

### Uygulama Akışı

```
[Splash]
   └─► [Giriş Yap]
            ├─► [Kayıt Ol] ──► [E-Posta Doğrulama]
            │                            └─► [Profil Kurulumu (BMR Hesaplama)]
            ├─► [Şifremi Unuttum] ──► [Şifre Sıfırla]
            └─► [Dashboard (Ana Ekran)]
                        ├─► [Öğün Ekle] ──► [FatSecret Arama / AI Kamera]
                        ├─► [Aktivite Ekle]
                        ├─► [Geçmiş]
                        ├─► [Profil]
                        └─► [Oruç Takibi]
```

---

## 📁 Proje Yapısı

```
kaloritakipapp/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/info/kaloritakip/
│           │   │
│           │   ├── 📱 Ekranlar (Activity)
│           │   │   ├── SplashActivity.java           # Açılış & yönlendirme
│           │   │   ├── LoginActivity.java            # Giriş ekranı
│           │   │   ├── RegisterActivity.java         # Üye kayıt
│           │   │   ├── VerificationActivity.java     # E-posta doğrulama
│           │   │   ├── ForgotPasswordActivity.java   # Şifre yenileme isteği
│           │   │   ├── ResetPasswordActivity.java    # Yeni şifre belirleme
│           │   │   ├── MainActivity.java             # BMR profil kurulumu
│           │   │   ├── DashboardActivity.java        # Ana ekran & adımsayar
│           │   │   ├── OgunEkleActivity.java         # Öğün ekleme & AI
│           │   │   ├── AktiviteEkleActivity.java     # Spor & kalori yakma
│           │   │   ├── GecmisActivity.java           # Geçmiş kayıtlar
│           │   │   ├── ProfilActivity.java           # Profil yönetimi
│           │   │   └── OrucActivity.java             # Aralıklı oruç
│           │   │
│           │   ├── 🏗️ OOP Katmanı
│           │   │   ├── IReportable.java              # Interface
│           │   │   ├── Consumable.java               # Abstract sınıf
│           │   │   ├── Food.java                     # Yiyecek (extends Consumable)
│           │   │   ├── Beverage.java                 # İçecek (extends Consumable)
│           │   │   └── InvalidCalorieException.java  # Özel istisna
│           │   │
│           │   └── 🗄️ Veri Katmanı
│           │       └── DatabaseHelper.java           # SQLite CRUD işlemleri
│           │
│           ├── res/
│           │   ├── layout/      # 13+ XML arayüz dosyası
│           │   ├── drawable/    # Vektör ikonlar, arka planlar
│           │   └── values/      # Renkler, temalar, stringler
│           │
│           └── AndroidManifest.xml
│
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## 👤 Proje Sahibi

<table>
  <tr>
    <td align="center">
      <b>Mustafa Nazlı</b><br/>
      <sub>Android Geliştirici</sub><br/><br/>
      📧 <a href="mailto:mustafanazli1137@gmail.com">mustafanazli1137@gmail.com</a><br/>
      🎓 Nesne Yönelimli Programlama II – Dönem Projesi
    </td>
  </tr>
</table>

---

## 📄 Lisans

Bu proje **eğitim amaçlı** geliştirilmiş olup ticari kullanım için tasarlanmamıştır.

---

<div align="center">
  <sub>KaloriTakip &nbsp;|&nbsp; Android &nbsp;|&nbsp; Java &nbsp;|&nbsp; NYP2 Dönem Projesi</sub>
</div>
