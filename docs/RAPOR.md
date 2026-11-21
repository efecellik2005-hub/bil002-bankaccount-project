# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** [AD SOYAD]  
**Öğrenci No:** 23010903102
**Tarih:** 21 Kasım 2026  
**Repo URL:** [PUBLIC GITHUB REPO URL]

## 1. Statik Test Sonuçları

Kaynak kod `maven-checkstyle-plugin:3.4.0` ve Checkstyle 10.17.0 ile incelendi. İlk çalıştırmada
TDD özelliğinde eklenen iki import için `ImportOrder` bulgusu oluştu; sıralama düzeltilerek analiz
yeniden çalıştırıldı ve sıfır ihlalle tamamlandı.

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Son durum |
|---|---|---|---|---|---|
| S-01 | Checkstyle | `AccountService.java:13` | `ImportOrder` | Düşük | Düzeltildi |
| S-02 | Checkstyle | `TransactionService.java:11` | `ImportOrder` | Düşük | Düzeltildi |

## 2. Kara Kutu Test Vakaları

Testler yalnızca gereksinim belgesindeki girişler, çıktılar ve iş kuralları temel alınarak
tasarlandı. `AccountServiceBlackBoxTest` içinde 29 test bulunmaktadır.

### 2.1 Denklik Sınıfı Bölümleme

| Test ID | Giriş sınıfı | Beklenen | Test metodu | Sonuç |
|---|---|---|---|---|
| EP-01 | Aktif hesap + pozitif yatırma | Bakiye artar | `deposit_gecerliMiktar_basarili` | Geçti |
| EP-02 | Negatif yatırma | Reddedilir | `deposit_negatifMiktar_reddedilmeli` | Geçti |
| EP-03 | Dondurulmuş hesaba yatırma | Reddedilir | `deposit_dondurulmusHesap_reddedilmeli` | Geçti |
| EP-04 | Kapalı hesaba yatırma | Reddedilir | `deposit_kapaliHesap_reddedilmeli` | Geçti |
| EP-05 | Geçersiz başlangıç bakiyesi | Reddedilir | `createAccount_negatifBaslangicBakiyesi_reddedilmeli` | **Hata buldu (H-06)** |

### 2.2 Sınır Değer Analizi

| Test ID | Değişken / sınır | Değer | Beklenen | Test metodu | Sonuç |
|---|---|---:|---|---|---|
| BVA-01 | Minimum yatırma altı | 0,00 | Reddedilir | `deposit_sifirTL_sinirDegeri` | **Hata buldu (H-01)** |
| BVA-02 | Minimum geçerli yatırma | 0,01 | Kabul | `deposit_birKurus_minimumGecerli` | Geçti |
| BVA-03 | STANDARD yatırma sınırı | 10.000,00 | Kabul | `deposit_standartMaksimum_10000TL` | Geçti |
| BVA-04 | STANDARD sınır üstü | 10.000,01 | Reddedilir | `deposit_standartMaksimumuAsan_10000Virgul01TL` | Geçti |
| BVA-05 | PREMIUM yatırma sınırı | 50.000,00 / 50.000,01 | Kabul / ret | `deposit_premiumMaksimum_50000TL` / `deposit_premiumMaksimumuAsan_50000Virgul01TL` | Geçti |
| BVA-06 | Bakiyenin tamamını çekme | 100,00 / 100,00 | Kabul | `withdraw_tamBakiye_cekilebilmeli` | **Hata buldu (H-02)** |
| BVA-07 | Bakiyenin bir kuruş üstü | 100,01 / 100,00 | Reddedilir | `withdraw_bakiyedenFazla_reddedilmeli` | Geçti |

### 2.3 Transfer Karar Tablosu

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 |
|---|---|---|---|---|---|
| Kaynak ACTIVE | Evet | Hayır | Evet | Evet | Evet |
| Hedef ACTIVE | Evet | Evet | Hayır | Evet | Evet |
| Farklı hesap | Evet | Evet | Evet | Hayır | Evet |
| Bakiye yeterli | Evet | Evet | Evet | Evet | Hayır |
| Beklenen | Başarılı | Ret | Ret | Ret | Ret |
| Test ID | DT-01 | DT-02 | DT-03 | DT-04 | DT-05 |
| Sonuç | Geçti | Geçti | **H-04** | **H-05** | Geçti |

### 2.4 Durum Geçişleri

| Test ID | Başlangıç | Olay | Beklenen | Test metodu | Sonuç |
|---|---|---|---|---|---|
| ST-01 | ACTIVE | freeze | FROZEN | `hesap_aktiftenDonduruldu` | Geçti |
| ST-02 | FROZEN | unfreeze | ACTIVE | `hesap_donduruldutanAktife` | Geçti |
| ST-03 | ACTIVE, bakiye 0 | close | CLOSED | `hesap_aktiftenKapali` | Geçti |
| ST-04 | FROZEN, bakiye 0 | close | CLOSED | `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` | Geçti |
| ST-05 | CLOSED | unfreeze | Ret / CLOSED | `hesap_kapaliHesapYenidenAcilamaz` | Geçti |
| ST-06 | FROZEN | freeze | Ret / FROZEN | `hesap_zatenDondurulmuskenTekrarDondurma_reddedilmeli` | **H-07** |
| ST-07 | ACTIVE, bakiye > 0 | close | Ret / ACTIVE | `hesap_bakiyesiVarkenKapatma_reddedilmeli` | **H-08** |
| ST-08 | ACTIVE | unfreeze | Ret / ACTIVE | `hesap_aktifkenCozme_reddedilmeli` | Geçti |
| ST-09 | FROZEN, bakiye > 0 | close | Ret / FROZEN | `hesap_dondurulmusVeBakiyeliykenKapatma_reddedilmeli` | **H-08** |
| ST-10 | CLOSED | freeze | Ret / CLOSED | `hesap_kapaliykenDondurma_reddedilmeli` | Geçti |
| ST-11 | CLOSED | close | Ret / CLOSED | `hesap_kapaliykenTekrarKapatma_reddedilmeli` | Geçti |

## 3. Beyaz Kutu Test ve Kod Kapsamı

Tüm testler (`@hata` dahil) çalıştırılarak JaCoCo raporu üretildi.

| Sınıf | Dal kapsamı | Satır kapsamı |
|---|---:|---:|
| `AccountService` | %85,4 (41/48) | %98,2 |
| `TransactionService` | %100 (4/4) | %100 |
| **Service paketi toplamı** | **%86,5 (45/52)** | **%98,5** |

Hedef olan service paketi dal kapsamı ≥ %80 sağlandı. Kapsanamayan dallar ağırlıklı olarak rastgele
hesap numarası çakışması ve aynı hatanın birden fazla kombinasyonla tekrarlandığı koruma dallarıdır.

![JaCoCo kapsam raporu](img/jacoco.png)

Ham çıktı: [`docs/kapsama/jacoco.csv`](kapsama/jacoco.csv)

## 4. TDD Uygulaması

**Yeni özellik:** `GET /api/accounts/{accountNumber}/summary`; toplam yatırılan tutarı, toplam çekilen
tutarı ve işlem sayısını döndürür.

| Aşama | Commit | Yapılan iş | Kanıt |
|---|---|---|---|
| Red | `3539c57` | Endpoint için önce entegrasyon testi yazıldı | Test 404 ile başarısız oldu |
| Green | `d37dc35` | En küçük controller/DTO/hesaplama kodu eklendi | Test geçti |
| Refactor | `c12f467` | Özet hesaplama `TransactionService` içine taşındı | Tüm temiz testler geçti |

Red aşamasındaki temel hata: `Status expected:<200> but was:<404>`. Refactor sonrasında dış davranış
değişmeden sorumluluk servis katmanına taşındı.

## 5. BDD / Cucumber Senaryoları

| Feature | Senaryo/örnek sayısı | Kapsam | Sonuç |
|---|---:|---|---|
| `para_yatirma.feature` | 4 | Geçerli yatırma, sıfır, limit sınırı | 2 geçti, 1 hata örneği ve sınırlar kanıtlandı |
| `para_cekme.feature` | 3 | Normal, tam bakiye, yetersiz bakiye | 2 geçti, 1 hata buldu |
| `transfer.feature` | 3 | Başarılı, donmuş hedef, aynı hesap | 1 geçti, 2 hata buldu |
| `hesap_durumu.feature` | 3 | Dondurma/çözme/kapatma | 2 geçti, 1 hata buldu |
| `faiz.feature` | 3 | STANDARD, PREMIUM, donmuş hesap | 1 geçti, 2 hata buldu |

Toplam 5 feature ve 16 çalıştırılabilir senaryo/örnek vardır. Hata gösteren senaryolar `@hata`
etiketlidir. Aynı adım tanımlarının tekrarını önlemek için tüm ortak adımlar `BankacilikAdimlari`
sınıfında tutuldu.

## 6. Entegrasyon ve API Testleri

MockMvc ile hesap oluşturma/listeleme/sorgulama, para yatırma/çekme, durum işlemleri, faiz, geçmiş ve
transfer uçları başarılı ve hatalı isteklerle sınandı. Toplam 18 controller entegrasyon testi ve bir
TDD entegrasyon testi vardır.

| Test ID | Metot | Endpoint | Beklenen | Sonuç |
|---|---|---|---:|---|
| API-01 | POST | `/api/accounts` | 201 | Geçti |
| API-02 | POST | `/api/accounts` (geçersiz tür) | 400 | Geçti |
| API-03 | GET | `/api/accounts/{no}` | 200 | Geçti |
| API-04 | GET | `/api/accounts/{olmayan}` | 404 | **200 döndü (H-12)** |
| API-05 | POST | `/{no}/deposit` | 200 | Geçti |
| API-06 | POST | `/{no}/withdraw` (yetersiz) | 422 | Geçti |
| API-07 | POST | `/{no}/close` (bakiyeli) | 409 | **200 döndü (H-08)** |
| API-08 | POST | `/api/transactions/transfer` | 200 | Geçti |
| API-09 | POST | `/api/transactions/transfer` (0 TL) | 400 | Geçti |
| API-10 | GET | `/{no}/summary` | 200 | Geçti |

Postman koleksiyonu `docs/postman/` altındadır; hesap numarası koleksiyon değişkenine aktarılır ve
istekler `pm.test(...)` kontrolleri içerir.

## 7. Performans Testi

`performans/bankaccount-yuk-testi.jmx`, 10 saniyede yükselen 50 eşzamanlı kullanıcıyla 60 saniye
boyunca para yatırma ve bakiye sorgulama istekleri gönderir. Her iki istekte HTTP 200 doğrulaması
vardır.

| Senaryo | Kullanıcı | Ortalama | 90p | Throughput | Hata % |
|---|---:|---:|---:|---:|---:|
| Canlı servis: yatırma + sorgulama | 50 | 7.818,94 ms | 42.080 ms | 5,44 istek/sn | %17,064 |

Testte 545 örnek oluştu. Bunların 452'si başarılı, 93'ü bağlantı kurulamadığı için başarısızdır.
Başarılı isteklerin 237'si 10 TL yatırma işlemidir. Buna göre beklenen son bakiye 2.370 TL iken
canlı servis 1.970 TL döndürmüştür. Başarılı HTTP yanıtına rağmen 400 TL'lik güncelleme kaybı,
eşzamanlı yatırmalarda lost-update / yarış durumu bulunduğunu göstermektedir. Bu nedenle yalnızca
yanıt süresi değil, veri tutarlılığı açısından da kritik bir darboğaz vardır.

![JMeter canlı servis dashboard](img/jmeter-dashboard.png)

Ham CSV `performans/sonuclar/canli-sonuclar.csv`, tam HTML dashboard ise
`performans/sonuclar/html/index.html` altındadır. Öğrenciye özel token sonuçlardan temizlenmiş ve
repoya yazılmamıştır.

## 8. CI/CD Pipeline

Mevcut `.github/workflows/ci.yml` korunmuştur. Temiz test grubu yerelde 55/55 geçti; Checkstyle
sıfır ihlalle tamamlandı. `@hata` grubu 25 beklenen kırmızı sonuç (22 assertion failure, 3 beklenen
davranışta fırlatılan istisna) üreterek kasıtlı hataları kanıtladı. GitHub'a push sonrasında Actions
ekran görüntüsü bu bölüme eklenmelidir.

## 9. Bulunan Hatalar

| Hata | Gereksinim | Açıklama / beklenen → gerçekleşen | Yakalayan test | Teknik | Etki |
|---|---|---|---|---|---|
| H-01 | R-2.2 | 0 TL yatırma reddedilmeli → kabul edildi | `deposit_sifirMiktar_reddedilmeli` | EP/BVA/BDD | Orta |
| H-02 | R-3.4 | Bakiyenin tamamı çekilebilmeli → `InsufficientBalanceException` | `withdraw_tamBakiye_cekilebilmeli` | BVA/BDD | Orta |
| H-03 | R-3.3 | FROZEN hesaptan çekim reddedilmeli → işlem yapıldı | `withdraw_dondurulmusHesap_islemReddedilmeli` | Beyaz kutu | Yüksek |
| H-04 | R-4.3 | FROZEN hedef transfer alamamalı → transfer tamamlandı | `transfer_hedefDondurulmus_reddedilmeli` | Karar tablosu/BDD | Yüksek |
| H-05 | R-4.4 | Aynı hesaba transfer reddedilmeli → kabul edildi | `transfer_ayniHesap_reddedilmeli` | Karar tablosu/BDD | Yüksek |
| H-06 | R-1.4 | Negatif ilk bakiye reddedilmeli → hesap açıldı | `createAccount_negatifBaslangicBakiyesi_reddedilmeli` | EP | Yüksek |
| H-07 | R-5.1 | FROZEN hesap yeniden dondurulmamalı → kabul edildi | `hesap_zatenDondurulmuskenTekrarDondurma_reddedilmeli` | Durum geçişi | Orta |
| H-08 | R-7.2 | Bakiyeli hesap kapatılamamalı → CLOSED yapıldı | `hesap_bakiyesiVarkenKapatma_reddedilmeli` | Durum geçişi/API | Kritik |
| H-09 | R-8.2, R-8.3 | Faiz ondalıklı/kuruşa yuvarlanmalı → tamsayı kaybı oluştu | `calculateInterest_premiumHesap_dogruFaizVeYuvarlama` | Beyaz kutu/BDD/API | Kritik |
| H-10 | Bölüm 3, R-3.5 | PREMIUM tam 20.000 TL günlük sınır kabul edilmeli → reddedildi | `withdraw_gunlukLimitKontrol_premiumTamSinir` | BVA/beyaz kutu | Orta |
| H-11 | G-6, R-3.5 | Önceki gün çekimi bugünkü limite katılmamalı → katıldı | `withdraw_oncekiGunKaydiBugununLimitineDahilEdilmemeli` | Beyaz kutu | Yüksek |
| H-12 | R-2.7 | Reddedilen yatırma denemesi FAILED kaydı oluşturmalı → kayıt yok | `deposit_reddedilenDeneme_failedKaydiOlusturmali` | Beyaz kutu | Düşük |
| H-13 | API hata tablosu | Olmayan hesap GET isteği 404 dönmeli → 200/null döndü | `getAccount_bulunamayan_404Donmeli` | API | Orta |
| H-14 | G-5, R-2.5 | 237 başarılı 10 TL yatırma sonunda 2.370 TL beklenirken 1.970 TL kaldı; 400 TL güncelleme kayboldu | `bankaccount-yuk-testi.jmx` + bakiye doğrulaması | Performans/eşzamanlılık | Kritik |

Her hata, ilgili testte başlangıç hesabı oluşturulup tabloda yazan işlem tek kez uygulanarak yeniden
üretilebilir. Hata testleri uygulama düzeltilmediği sürece kırmızı kalacak şekilde `hata` etiketiyle
ayrılmıştır.

## 10. Sonuç ve Değerlendirme

EP ve BVA özellikle sıfır, tam bakiye ve limit sınırı hatalarını; karar tablosu iki hesabın birlikte
değerlendirildiği transfer eksiklerini; durum geçişi ise bakiyeli kapatma ve yinelenen dondurma
hatalarını görünür yaptı. Beyaz kutu yaklaşımı önceki güne ait işlemin yanlış filtrelenmesi ve FAILED
kayıt dalının hiç bulunmaması gibi dışarıdan seçilmesi zor kusurları yakaladı. API testleri servis
sonucu doğru olsa bile HTTP durum kodunun yanlış olabileceğini gösterdi.
Canlı yük testi ise tekil isteklerde görülmeyen kritik bir eşzamanlılık hatasını ortaya çıkardı:
başarılı dönen yatırmaların bir bölümü bakiyeye yansımadı. Bu bulgu, G-5 atomiklik kuralının yük
altında korunmadığını ve finansal veri kaybı riski bulunduğunu gösterir.

Projeye yeniden başlansaydı önce gereksinim-test izlenebilirlik matrisi oluşturulur, zamana bağlı
kurallar için saat bağımlılığı en başta soyutlanır ve performans testi için ayrı, tekrar üretilebilir
veri hazırlama adımı eklenirdi. Testler kasıtlı üretim hatalarını düzeltmeden davranışı kanıtlamakta;
TDD kapsamında yalnızca yeni hesap özeti özelliği eklenmiştir.
