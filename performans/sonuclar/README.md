# Canlı performans testi sonucu

Test 21 Kasım 2026 tarihinde öğrenciye özel canlı servis örneğinde çalıştırıldı. Gizli token CSV,
HTML dashboard ve ekran görüntüsünden temizlendi; repoya yazılmadı.

| Ölçü | Sonuç |
|---|---:|
| Eşzamanlı kullanıcı | 50 |
| Süre | 60 saniye (+ açık isteklerin tamamlanması) |
| Toplam örnek | 545 |
| Başarılı / başarısız | 452 / 93 |
| Ortalama yanıt | 7.818,94 ms |
| 90. persentil | 42.080 ms |
| Throughput | 5,44 istek/sn |
| Hata oranı | %17,064 |
| Başarılı yatırma | 237 × 10 TL |
| Beklenen / gerçek bakiye | 2.370 TL / 1.970 TL |

Başarılı yatırma yanıtlarına rağmen 400 TL bakiyeye yansımadı. Bu sonuç, aynı hesaba eşzamanlı
güncellemede kritik lost-update / yarış durumu bulunduğunu kanıtlar.

Dosyalar:

- `canli-sonuclar.csv`: ham JMeter sonuçları
- `html/index.html`: etkileşimli HTML dashboard
- `jmeter-dashboard.png`: dashboard ekran görüntüsü
- `sonuclar.csv`: test planındaki Result Collector çıktısı

## Yeniden çalıştırma

1. Portalda örneği başlatın ve yeni bir STANDARD hesap oluşturun.
2. JMeter test planındaki `basePath` değerini `/s/<TOKEN>`, `accountNo` değerini yeni hesap numarası yapın.
3. Komut satırından çalıştırın:

```bash
jmeter -n -t performans/bankaccount-yuk-testi.jmx \
  -JbasePath=/s/<TOKEN> -JaccountNo=<HESAP_NO> \
  -l performans/sonuclar/sonuclar.csv \
  -e -o performans/sonuclar/html
```

Test 50 eşzamanlı kullanıcıyla 60 saniye boyunca para yatırma ve bakiye sorgulama istekleri gönderir.
