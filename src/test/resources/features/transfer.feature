# language: tr
Özellik: Hesaplar arası transfer

  Senaryo: İki aktif hesap arasında transfer yapılır
    Diyelim ki kaynak adlı STANDARD türünde 1000 TL bakiyeli aktif hesap
    Ve hedef adlı STANDARD türünde 100 TL bakiyeli aktif hesap
    Eğer ki kaynak hesabından hedef hesabına 200 TL transfer edilmeye çalışılır
    O zaman işlem başarılı olmalı
    Ve kaynak hesabının bakiyesi 800 TL olmalı
    Ve hedef hesabının bakiyesi 300 TL olmalı

  @hata
  Senaryo: Dondurulmuş hedefe transfer reddedilir
    Diyelim ki kaynak adlı STANDARD türünde 1000 TL bakiyeli aktif hesap
    Ve hedef adlı STANDARD türünde 100 TL bakiyeli aktif hesap
    Ve hedef hesabı dondurulmuş
    Eğer ki kaynak hesabından hedef hesabına 200 TL transfer edilmeye çalışılır
    O zaman işlem reddedilmeli

  @hata
  Senaryo: Aynı hesaba transfer reddedilir
    Diyelim ki kaynak adlı STANDARD türünde 1000 TL bakiyeli aktif hesap
    Eğer ki kaynak hesabından kaynak hesabına 100 TL transfer edilmeye çalışılır
    O zaman işlem reddedilmeli
