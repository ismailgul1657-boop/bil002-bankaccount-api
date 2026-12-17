# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** İsmail Gül
**Öğrenci No:** 24010903026
**Tarih:** 17 Aralık 2026
**Kısım 1 Repo URL (BankAccount):** https://github.com/ismailgul1657-boop/bil002-bankaccount-api.git
**Kısım 2 Repo URL (Selenium + Cucumber):** 

> Bu rapor **tek bir PDF** olarak **BYS üzerinden** teslim edilir (son tarih: **18 Aralık 2026 Cuma**; dosya adı: `24010903026_IsmailGul_BIL002.pdf`).

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları (Checkstyle)

`mvn checkstyle:check` çalıştırıldı; tüm test ve TDD kodları Checkstyle kurallarından geçti (`BUILD SUCCESS`).

| # | Araç | Kapsam | Kural / Bulgu | Önem | Yorum |
|---|------|--------|---------------|------|-------|
| 1 | Checkstyle | Tüm proje (`src/main` ve `src/test`) | İhlal yok (`BUILD SUCCESS`) | Bilgi | Tüm commit'ler Checkstyle uyumlu |

---

## 2. Kara Kutu Test Vakaları

Sınıf: `src/test/java/tr/edu/sakarya/bil002/blackbox/AccountServiceBlackBoxTest.java` (26 geçen test + 13 `@Tag("hata")` test).

### 2.1 Denklik Sınıfı Tablosu (EP)

| Test ID | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---------|-------|----------|-------------|-------|
| EP-01 | Geçerli STANDARD hesap açma | ACTIVE, doğru bakiye | ACTIVE, doğru bakiye | ✔ |
| EP-02 | Boş müşteri adı | Hata | Hata fırlatıldı | ✔ |
| EP-03 | Geçersiz hesap türü (`VIP`, `standard`) | Hata | Hata fırlatıldı | ✔ |
| EP-04 | Negatif başlangıç bakiyesi | Hata | Hesap açıldı (201) | ✘ (`@Tag("hata")`) |

### 2.2 Sınır Değer Analizi Tablosu (BVA)

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---------|----------|-------|-------------|----------|-------------|-------|
| BVA-01 | Yatırma tutarı | 0 / 0.01 | 0 TL | Reddedilmeli | Kabul edildi | ✘ (`@Tag("hata")`) |
| BVA-02 | STANDARD tek seferlik yatırma | 10.000 | 10.000 / 10.001 | 10.000 kabul, 10.001 ret | Doğru | ✔ |
| BVA-03 | PREMIUM tek seferlik yatırma | 50.000 | 50.000 / 50.001 | 50.000 kabul, 50.001 ret | Doğru | ✔ |
| BVA-04 | Tam bakiye çekim | Bakiye | 500 / 500 | 0 TL kalmalı | Reddedildi | ✘ (`@Tag("hata")`) |
| BVA-05 | PREMIUM günlük çekim limiti | 20.000 | 20.000 | Kabul edilmeli | Reddedildi | ✘ (`@Tag("hata")`) |

### 2.3 Karar Tablosu ve 2.4 Durum Geçiş Tablosu

Transfer kuralları (kaynak/hedef durumu × aynı hesap × bakiye yeterliliği) ile hesap durum geçişlerinin (`ACTIVE ↔ FROZEN → CLOSED`) tüm satırları `AccountServiceBlackBoxTest` içinde test edilmiştir. Dondurulmuş hesaptan çekim ve zaten dondurulmuş hesabı tekrar dondurma hataları `@Tag("hata")` ile işaretlenmiştir.

---

## 3. Beyaz Kutu Test Sonuçları (JaCoCo)

Sınıflar: `AccountServiceWhiteBoxTest` ve `TransactionServiceWhiteBoxTest`. JaCoCo çıktısı: `docs/kapsama/jacoco.csv`.

- **`service` Paketi Dal Kapsamı (Branch Coverage):** **%100** (52/52 dal — `AccountService`: 48/48, `TransactionService`: 4/4)
- **`service` Paketi Satır Kapsamı (Line Coverage):** **%100** (131/131 satır — `AccountService`: 109/109, `TransactionService`: 22/22)

| Sınıf | Dal (Missed / Covered) | Satır (Missed / Covered) | Kapsama % |
|-------|------------------------|--------------------------|-----------|
| `AccountService` | 0 / 48 | 0 / 109 | %100 |
| `TransactionService` | 0 / 4 | 0 / 22 | %100 |

---

## 4. TDD Uygulaması

- **Özellik:** `GET /api/accounts/{no}/summary` (toplam yatırılan, toplam çekilen ve işlem sayısı)
- **Kırmızı (Red) — `de8ea8f`:** `AccountSummaryIntegrationTest` eklendi; 3 testten 2'si `Status expected:<200> but was:<404>` ile başarısız oldu.
- **Yeşil (Green) — `75a5022`:** `AccountSummary` DTO, `AccountService.getAccountSummary` ve `AccountController.getSummary` eklendi; 3/3 test geçti.
- **Yeniden Düzenleme (Refactor) — `c31616e`:** Özet hesaplama mantığı `TransactionService.buildSummary` ve `sumSuccessfulByType` metotlarına taşındı; Checkstyle ve tüm 58 ana test geçti.

---

## 5. BDD Senaryoları (Cucumber)

`src/test/resources/features/` altında örnek hariç 5 `.feature` dosyası ve adım tanımları (`ParaYatirmaAdimlari`, `EkSenaryoAdimlari`) bulunmaktadır. Toplam 29 ana senaryo geçti, 11 `@hata` senaryosu kasıtlı hataları yakaladı.

| Feature Dosyası | Odak | Durum |
|-----------------|------|-------|
| `para_cekme.feature` | Günlük limit, tam bakiye ve dondurulmuş hesap çekim kuralları | ✔ (hata senaryoları `@hata`) |
| `hesap_acma.feature` | Zorunlu alan, hesap türü ve negatif bakiye kuralları | ✔ |
| `para_yatirma_limit.feature` | STANDARD/PREMIUM tek seferlik yatırma limitleri ve 0 TL kontrolü | ✔ |
| `faiz_ve_durum.feature` | Aylık faiz hesaplama ve durum geçişleri | ✔ |
| `transfer.feature` / örnek senaryolar | Hesaplar arası transfer kuralları | ✔ |

---

## 6. Entegrasyon ve API Testleri

- `AccountControllerIntegrationTest`: 8 ana test geçti, 2 `@Tag("hata")` testi hataları yakaladı.
- Postman koleksiyonu: `docs/postman/bankaccount.postman_collection.json` (14 istek, `pm.test(...)` doğrulamaları ve değişken taşıma içerir).

---

## 7. Performans Testi Sonuçları (Canlı Servis)

JMeter planı `performans/bankaccount-yuk-testi.jmx` olarak eklenmiş, canlı servis (`https://lab.mykucukkara.com`) üzerindeki ham ve özet sonuçlar `performans/sonuclar/` altına kaydedilmiştir.

| Senaryo | Kullanıcı Sayısı | İstek | Başarılı | Ort. Yanıt (ms) | 90p (ms) | RPS | Hata % | Beklenen / Gerçek Bakiye |
|---------|------------------|-------|----------|-----------------|----------|-----|--------|--------------------------|
| Eşzamanlı Deposit (10 TL) | 50 | 200 | 199 | 536.3 | 596.6 | 9.83 | 0.5% | **1990.0 / 910.0 TL** (1080 TL kayıp!) |
| Eşzamanlı Transfer (10 TL) | 20 | 100 | 84 | 501.7 | 388.5 | 5.00 | 16.0% | **10000.0 / 9940.0 TL** (60 TL kayıp!) |

**Yorum:** Eşzamanlı `deposit` ve `transfer` isteklerinde veritabanı kilitlemesi / atomik güncelleme olmadığı için ciddi **race condition (kayıp güncelleme)** oluşmuştur. 199 başarılı yatırmada 1080 TL, transfer testinde ise 60 TL kaybolmuştur. Transfer testinde hata oranının %16'ya çıkması eşzamanlı kilit/çakışma darboğazını göstermektedir.

---

## 8. CI/CD Pipeline

- `.github/workflows/ci.yml` dosyası değiştirilmemiştir.
- Yerel doğrulama: `mvn test -DexcludedGroups=hata` → **76 test geçti, 0 hata** (`BUILD SUCCESS`).
- Hata testleri: `mvn test -Dgroups=hata` → **31 testin tamamı kasıtlı hataları yakaladı**.
- Checkstyle: `mvn checkstyle:check` → **`BUILD SUCCESS`**.

---

## 9. Bulunan Hatalar (Özet)

| Hata No | Açıklama | Beklenen / Gerçekleşen | Yakalayan Test / Kaynak | Teknik | Etki |
|---------|----------|------------------------|-------------------------|--------|------|
| H-01 | Negatif başlangıç bakiyesi kabul ediliyor | Ret (400) / Hesap açıldı (201) | `AccountServiceBlackBoxTest`, `hesap_acma.feature`, Canlı servis | EP / BDD / Canlı | Yüksek |
| H-02 | 0 TL para yatırma kabul ediliyor | Ret (400) / Kabul (200) | `para_yatirma_limit.feature`, Canlı servis | BVA / BDD / Canlı | Orta |
| H-03 | Tam bakiye çekimi reddediliyor | 0 TL kalmalı / Reddedildi (422) | `para_cekme.feature`, Canlı servis | BVA / BDD / Canlı | Orta |
| H-04 | Dondurulmuş hesaptan çekime izin veriliyor | Ret / İzin verildi | `para_cekme.feature`, `AccountServiceBlackBoxTest` | Durum geçişi / BDD | Yüksek |
| H-05 | PREMIUM günlük çekim limiti tam sınır (20.000 TL) reddediliyor | Kabul / Ret | `para_cekme.feature`, `AccountServiceBlackBoxTest` | BVA / BDD | Orta |
| H-06 | Zaten dondurulmuş hesap tekrar dondurulabiliyor | Ret / 200 OK | `faiz_ve_durum.feature`, Canlı servis | Durum geçişi / Canlı | Orta |
| H-07 | PREMIUM aylık faizde kuruş kesiliyor | 1004.17 / 1004.0 TL | `faiz_ve_durum.feature`, Canlı servis | Beyaz kutu / BDD / Canlı | Kritik |
| H-08 | Bakiyeli hesap kapatılabiliyor | Ret (409) / 200 OK | `AccountControllerIntegrationTest`, Canlı servis | API / Canlı | Yüksek |
| H-09 | Olmayan hesap sorgusunda 404 yerine 200 dönüyor | 404 / 200 | `AccountControllerIntegrationTest`, Canlı servis | API / Canlı | Orta |
| H-10 | Eşzamanlı deposit/transfer işlemlerinde bakiye kaybı (race condition) | 1990 TL / 910 TL; 10000 TL / 9940 TL | Canlı servis yük testi (`yuk-testi-ozet.csv`) | Performans / Eşzamanlılık | Kritik |

---

## 10. Sonuç ve Değerlendirme

Birim ve entegrasyon testleriyle iş kuralı hataları (limit, durum geçişi, faiz yuvarlama, HTTP kodları) yakalanmış; **eşzamanlılık (race condition)** hatası ise yalnızca canlı serviste paralel yük altında ortaya çıkarak bakiye kaybına (1080 TL deposit, 60 TL transfer) neden olmuştur.

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

- **Repo URL:** 
- **Hedef Uygulama:** `https://www.saucedemo.com`
- **Mimari ve Tasarım:** Page Object Model (`LoginPage`, `InventoryPage`), `WebDriverWait` (explicit wait), JUnit 5 + Cucumber-JVM.
- **Kapsam:** 2 feature dosyası (`giris.feature`, `sepet.feature`) ve toplam 7 senaryo (geçerli giriş, 3 örnekli `Scenario Outline` ile geçersiz/kilitli/boş giriş, sepete ürün ekleme, sepette ürün doğrulama, sepetten çıkarma).
- **Çalıştırma ve Sonuç:** `mvn test` komutu tüm senaryoları başarıyla tamamlamıştır (`BUILD SUCCESS`).
