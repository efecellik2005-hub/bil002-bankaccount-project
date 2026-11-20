# language: tr
Özellik: Hesap durum geçişleri

  Senaryo: Aktif hesap dondurulur ve yeniden açılır
    Diyelim ki hesap adlı STANDARD türünde 0 TL bakiyeli aktif hesap
    Eğer ki hesap hesabı dondurulur
    O zaman hesap hesabının durumu FROZEN olmalı
    Eğer ki hesap hesabının dondurması kaldırılır
    O zaman hesap hesabının durumu ACTIVE olmalı

  Senaryo: Sıfır bakiyeli hesap kapatılır
    Diyelim ki hesap adlı STANDARD türünde 0 TL bakiyeli aktif hesap
    Eğer ki hesap hesabı kapatılmaya çalışılır
    O zaman işlem başarılı olmalı
    Ve hesap hesabının durumu CLOSED olmalı

  @hata
  Senaryo: Bakiyeli hesap kapatılamaz
    Diyelim ki hesap adlı STANDARD türünde 50 TL bakiyeli aktif hesap
    Eğer ki hesap hesabı kapatılmaya çalışılır
    O zaman işlem reddedilmeli
