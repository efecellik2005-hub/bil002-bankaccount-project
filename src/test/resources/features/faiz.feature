# language: tr
Özellik: Aylık faiz hesaplama

  @hata
  Senaryo: Standard hesaba yüzde üç yıllık oran uygulanır
    Diyelim ki hesap adlı STANDARD türünde 1000 TL bakiyeli aktif hesap
    Eğer ki hesap hesabına faiz uygulanmaya çalışılır
    O zaman işlem başarılı olmalı
    Ve hesap hesabının bakiyesi 1002,5 TL olmalı
    Ve hesap hesabının geçmişinde INTEREST kaydı olmalı

  @hata
  Senaryo: Premium faiz kuruşa yuvarlanır
    Diyelim ki hesap adlı PREMIUM türünde 1000 TL bakiyeli aktif hesap
    Eğer ki hesap hesabına faiz uygulanmaya çalışılır
    O zaman hesap hesabının bakiyesi 1004,17 TL olmalı

  Senaryo: Dondurulmuş hesaba faiz uygulanmaz
    Diyelim ki hesap adlı STANDARD türünde 1000 TL bakiyeli aktif hesap
    Ve hesap hesabı dondurulmuş
    Eğer ki hesap hesabına faiz uygulanmaya çalışılır
    O zaman işlem reddedilmeli
