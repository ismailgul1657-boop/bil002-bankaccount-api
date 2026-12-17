Feature: Faiz ve Hesap Durum Gecisleri
  Hesaplara aylik faiz uygulanir ve durum gecis kurallari denetlenir

  Scenario: Premium hesapta tam bolunen aylik faiz
    Given "PREMIUM" turunde 2400 TL bakiyeli ek hesap olusturulur
    When ek hesaba faiz uygulanmaya calisilir
    Then ek hesap bakiyesi 2410 TL olmalidir

  Scenario: Dondurulmus hesaba faiz uygulanamaz
    Given "STANDARD" turunde 1000 TL bakiyeli ek hesap olusturulur
    When ek hesap dondurulmaya calisilir
    And ek hesaba faiz uygulanmaya calisilir
    Then son ek islem reddedilmelidir

  Scenario: Aktif hesap yeniden aktiflestirilemez
    Given "STANDARD" turunde 100 TL bakiyeli ek hesap olusturulur
    When ek hesap aktiflestirilmeye calisilir
    Then son ek islem reddedilmelidir

  Scenario: Kapali hesap dondurulamaz
    Given "STANDARD" turunde 0 TL bakiyeli ek hesap olusturulur
    When ek hesap kapatilir
    And ek hesap dondurulmaya calisilir
    Then son ek islem reddedilmelidir

  Scenario: Dondurulmus sifir bakiyeli hesap kapatilabilir
    Given "STANDARD" turunde 0 TL bakiyeli ek hesap olusturulur
    When ek hesap dondurulmaya calisilir
    And ek hesap kapatilir
    Then ek hesap durumu "CLOSED" olmalidir

  @hata
  Scenario: Zaten dondurulmus hesap tekrar dondurulamaz
    Given "STANDARD" turunde 100 TL bakiyeli ek hesap olusturulur
    When ek hesap dondurulmaya calisilir
    And ek hesap dondurulmaya calisilir
    Then son ek islem reddedilmelidir

  @hata
  Scenario: Premium hesapta kuruslu aylik faiz dogru hesaplanmali
    Given "PREMIUM" turunde 1000 TL bakiyeli ek hesap olusturulur
    When ek hesaba faiz uygulanmaya calisilir
    Then ek hesap bakiyesi "1004.17" TL olmalidir
