Feature: Hesap Islemleri ve Transfer Kurallari
  Musteri para cekme, transfer, durum degisikligi ve faiz islemleri yapar

  Scenario: Gecerli miktarda para cekme
    Given 1000 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesaptan 400 TL cekilir
    Then hesabin bakiyesi 600 TL olmalidir

  Scenario Outline: Gecerli sinir degerlerde para cekme
    Given <baslangic> TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesaptan <cekim> TL cekilir
    Then hesabin bakiyesi <kalan> TL olmalidir

    Examples:
      | baslangic | cekim | kalan |
      | 500       | 100   | 400   |
      | 1000      | 999   | 1     |

  Scenario: Yetersiz bakiye ile para cekme reddedilmeli
    Given 100 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesaptan 200 TL cekilmeye calisilir
    Then islem basarisiz olmali ve hata firlatilmali
    And hesabin bakiyesi 100 TL olmalidir

  Scenario: Iki aktif hesap arasinda transfer
    Given 1000 TL bakiyeli aktif kaynak ve 200 TL bakiyeli aktif hedef hesap acilir
    When kaynak hesaptan hedef hesaba 300 TL gonderilir
    Then kaynak bakiye 700 TL ve hedef bakiye 500 TL olmalidir

  Scenario: Kaynak hesap dondurulmusse transfer reddedilmeli
    Given 1000 TL bakiyeli aktif kaynak ve 200 TL bakiyeli aktif hedef hesap acilir
    When kaynak hesap dondurulur
    And kaynak hesaptan hedef hesaba 100 TL gonderilmeye calisilir
    Then islem basarisiz olmali ve hata firlatilmali

  Scenario: Hesap dondurma ve yeniden aktiflestirme
    Given 300 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesap dondurulur
    Then hesabin durumu FROZEN olmalidir
    When hesap aktiflestirilir
    Then hesabin durumu ACTIVE olmalidir

  Scenario: Sifir bakiyeli hesap kapatma
    Given 0 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesap kapatilmaya calisilir
    Then hesabin durumu CLOSED olmalidir

  Scenario: Standart hesapta aylik tam faiz uygulama
    Given 12000 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesaba aylik faiz uygulanir
    Then hesabin bakiyesi 12030 TL olmalidir

  @hata
  Scenario: Dondurulmus hedef hesaba transfer reddedilmeli
    Given 1000 TL bakiyeli aktif kaynak ve 200 TL bakiyeli aktif hedef hesap acilir
    When hedef hesap dondurulur
    And kaynak hesaptan hedef hesaba 100 TL gonderilmeye calisilir
    Then islem basarisiz olmali ve hata firlatilmali

  @hata
  Scenario: Ayni hesaba transfer reddedilmeli
    Given 1000 TL bakiyeli aktif kaynak ve 200 TL bakiyeli aktif hedef hesap acilir
    When kaynak hesaptan kendi hesabina 100 TL gonderilmeye calisilir
    Then islem basarisiz olmali ve hata firlatilmali

  @hata
  Scenario: Bakiyeli hesap kapatilamamali
    Given 100 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesap kapatilmaya calisilir
    Then islem basarisiz olmali ve hata firlatilmali

  @hata
  Scenario: Kuruslu aylik faiz dogru hesaplanmali
    Given 1000 TL bakiyeli yeni bir STANDARD hesabi acilir
    When hesaba aylik faiz uygulanir
    Then hesabin bakiyesi "1002.50" TL olmalidir