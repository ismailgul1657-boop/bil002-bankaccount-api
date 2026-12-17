package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

public class HesapIslemleriAdimlari {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Account kaynak;
    private Account hedef;
    private Exception yakalananHata;

    @Given("{int} TL bakiyeli yeni bir {word} hesabi acilir")
    public void yeniHesapAcilir(int bakiye, String tur) {
        yakalananHata = null;
        hesap = accountService.createAccount("BDD Musteri", tur, (double) bakiye);
    }

    @Given("{int} TL bakiyeli aktif kaynak ve {int} TL bakiyeli aktif hedef hesap acilir")
    public void ikiAktifHesapAcilir(int kaynakBakiye, int hedefBakiye) {
        yakalananHata = null;
        kaynak = accountService.createAccount("Kaynak", "STANDARD", (double) kaynakBakiye);
        hedef = accountService.createAccount("Hedef", "STANDARD", (double) hedefBakiye);
    }

    @When("hesaptan {int} TL cekilir")
    public void hesaptanParaCekilir(int tutar) {
        accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
    }

    @When("hesaptan {int} TL cekilmeye calisilir")
    public void hesaptanParaCekilmeyeCalisilir(int tutar) {
        try {
            accountService.withdraw(hesap.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @When("kaynak hesaptan hedef hesaba {int} TL gonderilir")
    public void transferYapilir(int tutar) {
        accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), (double) tutar);
    }

    @When("kaynak hesaptan hedef hesaba {int} TL gonderilmeye calisilir")
    public void transferDenenir(int tutar) {
        try {
            accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @When("kaynak hesaptan kendi hesabina {int} TL gonderilmeye calisilir")
    public void ayniHesabaTransferDenenir(int tutar) {
        try {
            accountService.transfer(kaynak.getAccountNumber(), kaynak.getAccountNumber(), (double) tutar);
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @When("kaynak hesap dondurulur")
    public void kaynakDondurulur() {
        accountService.freezeAccount(kaynak.getAccountNumber());
    }

    @When("hedef hesap dondurulur")
    public void hedefDondurulur() {
        accountService.freezeAccount(hedef.getAccountNumber());
    }

    @When("hesap dondurulur")
    public void hesapDondurulur() {
        accountService.freezeAccount(hesap.getAccountNumber());
    }

    @When("hesap aktiflestirilir")
    public void hesapAktiflestirilir() {
        accountService.unfreezeAccount(hesap.getAccountNumber());
    }

    @When("hesap kapatilmaya calisilir")
    public void hesapKapatilmayaCalisilir() {
        try {
            accountService.closeAccount(hesap.getAccountNumber());
        } catch (Exception e) {
            yakalananHata = e;
        }
    }

    @When("hesaba aylik faiz uygulanir")
    public void hesabaAylikFaizUygulanir() {
        accountService.calculateInterest(hesap.getAccountNumber());
    }

    @Then("hesabin bakiyesi {int} TL olmalidir")
    public void hesabinBakiyesiOlmali(int beklenen) {
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertEquals(beklenen, gercek, 0.001);
    }

    @Then("hesabin bakiyesi {string} TL olmalidir")
    public void hesabinBakiyesiStringOlmali(String beklenen) {
        double gercek = accountService.getAccount(hesap.getAccountNumber()).getBalance();
        assertEquals(Double.parseDouble(beklenen), gercek, 0.001);
    }

    @Then("kaynak bakiye {int} TL ve hedef bakiye {int} TL olmalidir")
    public void transferBakiyeleriOlmali(int kaynakBeklenen, int hedefBeklenen) {
        assertEquals(kaynakBeklenen, accountService.getAccount(kaynak.getAccountNumber()).getBalance(), 0.001);
        assertEquals(hedefBeklenen, accountService.getAccount(hedef.getAccountNumber()).getBalance(), 0.001);
    }

    @Then("hesabin durumu {word} olmalidir")
    public void hesabinDurumuOlmali(String durum) {
        AccountStatus gercek = accountService.getAccount(hesap.getAccountNumber()).getStatus();
        assertEquals(AccountStatus.valueOf(durum), gercek);
    }

    @Then("islem basarisiz olmali ve hata firlatilmali")
    public void islemBasarisizOlmali() {
        assertNotNull(yakalananHata, "Hata bekleniyordu ama islem basarili oldu");
    }
}