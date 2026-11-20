# Canlı performans testi

Bu klasördeki sayısal sonuçlar öğrenciye özel canlı servis örneğinde üretilmelidir. Token depoya
yazılmamalıdır.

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
Raporlanacak ölçüler: ortalama yanıt süresi, yüzde 90 persentil, throughput, hata yüzdesi ve beklenen/gerçek
bakiye karşılaştırmasıdır.
