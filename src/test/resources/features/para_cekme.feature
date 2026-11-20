# language: tr
Özellik: Para çekme kuralları

  Senaryo: Geçerli tutar çekilir
    Diyelim ki hesap adlı STANDARD türünde 1000 TL bakiyeli aktif hesap
    Eğer ki hesap hesabından 250 TL çekilmeye çalışılır
    O zaman işlem başarılı olmalı
    Ve hesap hesabının bakiyesi 750 TL olmalı

  @hata
  Senaryo: Bakiyenin tamamı çekilebilir
    Diyelim ki hesap adlı STANDARD türünde 500 TL bakiyeli aktif hesap
    Eğer ki hesap hesabından 500 TL çekilmeye çalışılır
    O zaman işlem başarılı olmalı
    Ve hesap hesabının bakiyesi 0 TL olmalı

  Senaryo: Bakiyeden fazla çekim reddedilir
    Diyelim ki hesap adlı STANDARD türünde 500 TL bakiyeli aktif hesap
    Eğer ki hesap hesabından 500,01 TL çekilmeye çalışılır
    O zaman işlem reddedilmeli
