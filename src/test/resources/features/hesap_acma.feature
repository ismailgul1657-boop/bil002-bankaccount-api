Feature: Hesap Acma Kurallari
  Yeni banka hesabi acilirken zorunlu alan ve tur kurallari uygulanir

  Scenario: Gecerli STANDARD hesap acilisi
    Given musteri adi "Ahmet" tur "STANDARD" ve bakiye 250 TL ile hesap acma denenir
    Then yeni hesap durumu "ACTIVE" ve bakiyesi "250.0" olmalidir

  Scenario: Bos musteri adi ile hesap acilamamali
    Given musteri adi "" tur "STANDARD" ve bakiye 0 TL ile hesap acma denenir
    Then son ek islem reddedilmelidir

  Scenario Outline: Gecersiz hesap turu ile hesap acilamamali
    Given musteri adi "<isim>" tur "<tur>" ve bakiye <bakiye> TL ile hesap acma denenir
    Then son ek islem reddedilmelidir

    Examples:
      | isim  | tur      | bakiye |
      | Ahmet | VIP      | 0      |
      | Ahmet | standard | 100    |

  @hata
  Scenario: Negatif baslangic bakiyesi ile hesap acilamamali
    Given musteri adi "Ahmet" tur "STANDARD" ve bakiye -50 TL ile hesap acma denenir
    Then son ek islem reddedilmelidir
