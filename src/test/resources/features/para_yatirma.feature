# language: tr
Özellik: Para yatırma kuralları

  Senaryo: Aktif hesaba geçerli tutar yatırılır
    Diyelim ki hesap adlı STANDARD türünde 100 TL bakiyeli aktif hesap
    Eğer ki hesap hesabına 50 TL yatırılmaya çalışılır
    O zaman işlem başarılı olmalı
    Ve hesap hesabının bakiyesi 150 TL olmalı
    Ve hesap hesabının geçmişinde DEPOSIT kaydı olmalı

  @hata
  Senaryo: Sıfır tutar reddedilir
    Diyelim ki hesap adlı STANDARD türünde 100 TL bakiyeli aktif hesap
    Eğer ki hesap hesabına 0 TL yatırılmaya çalışılır
    O zaman işlem reddedilmeli

  Senaryo taslağı: Standard yatırma sınırları uygulanır
    Diyelim ki hesap adlı STANDARD türünde 0 TL bakiyeli aktif hesap
    Eğer ki hesap hesabına <tutar> TL yatırılmaya çalışılır
    O zaman <sonuc>

    Örnekler:
      | tutar    | sonuc               |
      | 10000    | işlem başarılı olmalı |
      | 10000,01 | işlem reddedilmeli    |
