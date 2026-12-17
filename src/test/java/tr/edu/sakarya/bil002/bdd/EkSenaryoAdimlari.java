package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

public class EkSenaryoAdimlari {

    @Autowired
    private AccountService accountService;

    private Account ekHesap;
    private Exception sonHata;

    @Given("musteri adi {string} tur {string} ve bakiye {int} TL ile hesap acma denenir")
    public void hesapAcmaDenenir(String isim, String tur, int bakiye) {
        sonHata = null;
        ekHesap = null;
        try {
            ekHesap = accountService.createAccount(isim, tur, (double) bakiye);
        } catch (Exception e) {
            sonHata = e;
        }
    }

    @Then("yeni hesap durumu {string} ve bakiyesi {string} olmalidir")
    public void yeniHesapKontrol(String durum, String bakiye) {
        assertNull(sonHata, "Beklenmeyen hata: " + sonHata);
        assertNotNull(ekHesap);
        assertEquals(AccountStatus.valueOf(durum), ekHesap.getStatus());
        assertEquals(Double.parseDouble(bakiye), ekHesap.getBalance(), 0.001);
    }

    @Given("{string} turunde {int} TL bakiyeli ek hesap olusturulur")
    public void ekHesapOlusturulur(String tur, int bakiye) {
        sonHata = null;
        ekHesap = accountService.createAccount("Ek Musteri", tur, (double) bakiye);
    }

    @When("ek hesaba {int} TL yatirma islemi yapilir")
    public void ekHesabaYatirma(int tutar) {
        sonHata = null;
        try {
            accountService.deposit(ekHesap.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            sonHata = e;
        }
    }

    @When("ek hesaba faiz uygulanmaya calisilir")
    public void ekHesabaFaiz() {
        sonHata = null;
        try {
            accountService.calculateInterest(ekHesap.getAccountNumber());
        } catch (Exception e) {
            sonHata = e;
        }
    }

    @When("ek hesap dondurulmaya calisilir")
    public void ekHesapDondur() {
        sonHata = null;
        try {
            accountService.freezeAccount(ekHesap.getAccountNumber());
        } catch (Exception e) {
            sonHata = e;
        }
    }

    @When("ek hesap aktiflestirilmeye calisilir")
    public void ekHesapAktiflestir() {
        sonHata = null;
        try {
            accountService.unfreezeAccount(ekHesap.getAccountNumber());
        } catch (Exception e) {
            sonHata = e;
        }
    }

    @When("ek hesap kapatilir")
    public void ekHesapKapat() {
        sonHata = null;
        try {
            accountService.closeAccount(ekHesap.getAccountNumber());
        } catch (Exception e) {
            sonHata = e;
        }
    }

    @Then("ek hesap bakiyesi {int} TL olmalidir")
    public void ekHesapBakiyeInt(int beklenen) {
        assertNull(sonHata, "Beklenmeyen hata: " + sonHata);
        assertEquals(beklenen, accountService.getAccount(ekHesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Then("ek hesap bakiyesi {string} TL olmalidir")
    public void ekHesapBakiyeStr(String beklenen) {
        assertNull(sonHata, "Beklenmeyen hata: " + sonHata);
        assertEquals(Double.parseDouble(beklenen),
                accountService.getAccount(ekHesap.getAccountNumber()).getBalance(), 0.001);
    }

    @Then("ek hesap durumu {string} olmalidir")
    public void ekHesapDurum(String durum) {
        assertNull(sonHata, "Beklenmeyen hata: " + sonHata);
        assertEquals(AccountStatus.valueOf(durum),
                accountService.getAccount(ekHesap.getAccountNumber()).getStatus());
    }

    @Then("son ek islem reddedilmelidir")
    public void sonEkIslemReddedilmeli() {
        assertNotNull(sonHata, "Hata bekleniyordu ama islem basarili oldu");
    }
}
