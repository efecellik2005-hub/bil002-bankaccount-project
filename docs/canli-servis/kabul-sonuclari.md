# Canlı Servis Kabul Testi Sonuçları

**Tarih:** 21 Kasım 2026  
**Öğrenci No:** 23010903102  
**Ortam:** `https://lab.mykucukkara.com/s/<TOKEN>`

Her akış için yeni test verisi oluşturuldu. Token, gerçek temel URL ve üretilen hesap numaraları bu
dosyada saklanmamıştır.

| ID | Metot | Endpoint | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---:|---:|---|
| LIVE-01 | POST | `/api/accounts` (STANDARD) | 201 | 201 | Geçti |
| LIVE-02 | POST | `/api/accounts` (PREMIUM) | 201 | 201 | Geçti |
| LIVE-03 | GET | `/api/accounts/{no}` | 200 | 200 | Geçti |
| LIVE-04 | POST | `/api/accounts/{no}/deposit` (500 TL) | 200 | 200 | Geçti |
| LIVE-05 | POST | `/api/accounts/{no}/deposit` (-1 TL) | 400 | 400 | Geçti |
| LIVE-06 | POST | `/api/accounts/{no}/withdraw` (100 TL) | 200 | 200 | Geçti |
| LIVE-07 | POST | `/api/transactions/transfer` | 200 | 200 | Geçti |
| LIVE-08 | GET | `/api/accounts/{no}/transactions` | 200 | 200 | Geçti |
| LIVE-09 | POST | `/api/accounts/{no}/freeze` | 200 | 200 | Geçti |
| LIVE-10 | POST | FROZEN hesaba `/deposit` | 409 | 409 | Geçti |
| LIVE-11 | POST | `/api/accounts/{no}/unfreeze` | 200 | 200 | Geçti |
| LIVE-12 | POST | `/api/accounts/{no}/interest` | 200 | 200 | Geçti |
| LIVE-13 | POST | `/api/accounts` (0 TL kapatma verisi) | 201 | 201 | Geçti |
| LIVE-14 | POST | `/api/accounts/{no}/close` | 200 | 200 | Geçti |
| LIVE-15 | POST | CLOSED hesaba tekrar `/close` | 409 | 409 | Geçti |
| LIVE-16 | GET | `/api/accounts/{olmayan}` | 404 | 200 | **Hata buldu (H-13)** |

**Özet:** 16 kontrolden 15'i beklenen HTTP durum kodunu verdi. LIVE-16, yerel MockMvc testiyle bulunan
H-13 kusurunu canlı dağıtım ortamında da yeniden üretti.
