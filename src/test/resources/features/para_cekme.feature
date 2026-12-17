Feature: Para Cekme Islemleri
  Musteri hesabindan para ceker ve gunluk limitlere tabi tutulur

  Scenario: Premium hesaptan gunluk limit altinda cekim
    Given 30000 TL bakiyeli yeni bir PREMIUM hesabi acilir
    When hesaptan 15000 TL cekilir
    Then hesabin bakiyesi 15000 TL olmalidir

  Scenario Outline: Standart hesaptan gecerli tutar cekimleri
    Given <baslangic> TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesaptan <tutar> TL cekilir
    Then hesabin bakiyesi <kalan> TL olmalidir

    Examples:
      | baslangic | tutar | kalan |
      | 2000      | 500   | 1500  |
      | 5000      | 4999  | 1     |

  Scenario: Standart gunluk cekim limitini asma reddedilmeli
    Given 10000 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesaptan 5001 TL cekilmeye calisilir
    Then islem basarisiz olmali ve hata firlatilmali

  @hata
  Scenario: Bakiyenin tamami cekilebilmeli
    Given 500 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesaptan 500 TL cekilir
    Then hesabin bakiyesi 0 TL olmalidir

  @hata
  Scenario: Dondurulmus hesaptan cekim reddedilmeli
    Given 500 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesap dondurulur
    And hesaptan 100 TL cekilmeye calisilir
    Then islem basarisiz olmali ve hata firlatilmali

  @hata
  Scenario: Premium gunluk limit tam sinir 20000 TL cekilebilmeli
    Given 30000 TL bakiyeli yeni bir PREMIUM hesabi acilir
    When hesaptan 20000 TL cekilir
    Then hesabin bakiyesi 10000 TL olmalidir
