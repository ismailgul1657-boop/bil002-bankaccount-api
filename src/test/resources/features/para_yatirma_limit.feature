Feature: Para Yatirma Limit Kurallari
  Hesap turune gore tek seferlik para yatirma sinirlari uygulanir

  Scenario Outline: Gecerli tek seferlik yatirma limitleri
    Given "<tur>" turunde 0 TL bakiyeli ek hesap olusturulur
    When ek hesaba <tutar> TL yatirma islemi yapilir
    Then ek hesap bakiyesi <beklenen> TL olmalidir

    Examples:
      | tur      | tutar | beklenen |
      | STANDARD | 10000 | 10000    |
      | PREMIUM  | 50000 | 50000    |

  Scenario Outline: Tek seferlik yatirma limitini asan tutar reddedilmeli
    Given "<tur>" turunde 0 TL bakiyeli ek hesap olusturulur
    When ek hesaba <tutar> TL yatirma islemi yapilir
    Then son ek islem reddedilmelidir

    Examples:
      | tur      | tutar |
      | STANDARD | 10001 |
      | PREMIUM  | 50001 |

  Scenario: Kapali hesaba para yatirma reddedilmeli
    Given "STANDARD" turunde 0 TL bakiyeli ek hesap olusturulur
    And ek hesap kapatilir
    When ek hesaba 100 TL yatirma islemi yapilir
    Then son ek islem reddedilmelidir

  @hata
  Scenario: Sifir TL yatirma reddedilmeli
    Given "STANDARD" turunde 100 TL bakiyeli ek hesap olusturulur
    When ek hesaba 0 TL yatirma islemi yapilir
    Then son ek islem reddedilmelidir
