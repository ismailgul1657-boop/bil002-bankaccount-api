package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    @Autowired
    private AccountService accountService;

    // ===================== EP TESTLERI =====================

    @Test
    void createAccount_bosAd_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("", "STANDARD", 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("   ", "STANDARD", 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount(null, "STANDARD", 0.0));
    }

    @Test
    void createAccount_gecersizTur_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", "standard", 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", "VIP", 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", null, 0.0));
    }

    @Test
    void createAccount_nullBaslangicBakiyesi_sifirOlmali() {
        Account acc = accountService.createAccount("Ali", "STANDARD", null);
        assertEquals(0.0, acc.getBalance(), 0.001);
        assertEquals(AccountStatus.ACTIVE, acc.getStatus());
    }

    @Tag("hata")
    @Test
    void createAccount_negatifBaslangicBakiyesi_reddedilmeli() {
        // R-1.4: Negatif baslangic bakiyesi reddedilmeli (Rapor: H-01)
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ali", "STANDARD", -100.0));
    }

    @Test
    void createAccount_hesapNumarasiOnHaneliVeBenzersizOlmali() {
        Account a1 = accountService.createAccount("Ali", "STANDARD", 0.0);
        Account a2 = accountService.createAccount("Veli", "STANDARD", 0.0);
        assertTrue(a1.getAccountNumber().matches("[1-9][0-9]{9}"));
        assertNotEquals(a1.getAccountNumber(), a2.getAccountNumber());
    }

    @Test
    void deposit_gecerliMiktar_basarili() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 100.0);
        Account updated = accountService.deposit(acc.getAccountNumber(), 250.50);
        assertEquals(350.50, updated.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void deposit_sifirMiktar_reddedilmeli() {
        // R-2.2: 0 TL yatirma reddedilmeli (Rapor: H-02)
        Account acc = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(acc.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(acc.getAccountNumber(), -50.0));
        assertEquals(100.0, accountService.getAccount(acc.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 100.0);
        accountService.freezeAccount(acc.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(acc.getAccountNumber(), 50.0));
        assertEquals(100.0, accountService.getAccount(acc.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        accountService.closeAccount(acc.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(acc.getAccountNumber(), 50.0));
    }

    @Tag("hata")
    @Test
    void deposit_reddedilenIslem_failedKaydiOlusturmali() {
        // R-2.7: Reddedilen yatirma FAILED kaydi olusturmali (Rapor: H-03)
        Account acc = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(acc.getAccountNumber(), -10.0));
        List<Transaction> history = accountService.getTransactionHistory(acc.getAccountNumber());
        assertTrue(history.stream().anyMatch(
                t -> t.getType() == TransactionType.DEPOSIT && t.getStatus() == TransactionStatus.FAILED));
    }

    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesap_reddedilmeli() {
        // R-3.3: Dondurulmus hesaptan cekim reddedilmeli (Rapor: H-04)
        Account acc = accountService.createAccount("Ali", "STANDARD", 500.0);
        accountService.freezeAccount(acc.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(acc.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void withdraw_kapaliHesap_reddedilmeli() {
        // R-3.3: Kapali hesaptan cekim reddedilmeli (Rapor: H-04)
        Account acc = accountService.createAccount("Ali", "STANDARD", 500.0);
        accountService.closeAccount(acc.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(acc.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void withdraw_reddedilenIslem_failedKaydiOlusturmali() {
        // R-3.8: Reddedilen cekim FAILED kaydi olusturmali (Rapor: H-07)
        Account acc = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(acc.getAccountNumber(), 500.0));
        List<Transaction> history = accountService.getTransactionHistory(acc.getAccountNumber());
        assertTrue(history.stream().anyMatch(
                t -> t.getType() == TransactionType.WITHDRAWAL && t.getStatus() == TransactionStatus.FAILED));
    }

    // ===================== BVA TESTLERI =====================

    @Tag("hata")
    @Test
    void deposit_sifirTL_sinirDegeri() {
        // R-2.2: Sinir degeri 0.00 TL reddedilmeli (Rapor: H-02)
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(acc.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        Account updated = accountService.deposit(acc.getAccountNumber(), 0.01);
        assertEquals(0.01, updated.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        Account updated = accountService.deposit(acc.getAccountNumber(), 10_000.0);
        assertEquals(10_000.0, updated.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimumuAsan_10001TL() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(acc.getAccountNumber(), 10_001.0));
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(acc.getAccountNumber(), 10_000.01));
    }

    @Test
    void deposit_premiumMaksimum_50000TL() {
        Account acc = accountService.createAccount("Ali", "PREMIUM", 0.0);
        Account updated = accountService.deposit(acc.getAccountNumber(), 50_000.0);
        assertEquals(50_000.0, updated.getBalance(), 0.001);
    }

    @Test
    void deposit_premiumMaksimumuAsan_50000_01TL() {
        Account acc = accountService.createAccount("Ali", "PREMIUM", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(acc.getAccountNumber(), 50_000.01));
    }

    @Tag("hata")
    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        // R-3.4: Bakiyenin tamami cekilebilmeli (Rapor: H-05)
        Account acc = accountService.createAccount("Ali", "STANDARD", 500.0);
        Account updated = accountService.withdraw(acc.getAccountNumber(), 500.0);
        assertEquals(0.0, updated.getBalance(), 0.001);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 500.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(acc.getAccountNumber(), 500.01));
        assertEquals(500.0, accountService.getAccount(acc.getAccountNumber()).getBalance(), 0.001);
    }

    // ===================== DURUM GECIS TESTLERI =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 200.0);
        Account frozen = accountService.freezeAccount(acc.getAccountNumber());
        assertEquals(AccountStatus.FROZEN, frozen.getStatus());
        assertEquals(200.0, frozen.getBalance(), 0.001);
    }

    @Test
    void hesap_aktifHesapCozulemez() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 200.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(acc.getAccountNumber()));
    }

    @Test
    void hesap_donduruldutanAktife() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 200.0);
        accountService.freezeAccount(acc.getAccountNumber());
        Account active = accountService.unfreezeAccount(acc.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE, active.getStatus());
        assertEquals(200.0, active.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void hesap_dondurulmusHesapTekrarDondurulamaz() {
        // R-5.1: Zaten FROZEN hesap tekrar dondurulamaz (Rapor: H-10)
        Account acc = accountService.createAccount("Ali", "STANDARD", 100.0);
        accountService.freezeAccount(acc.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(acc.getAccountNumber()));
    }

    @Test
    void hesap_aktiftenKapali() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        Account closed = accountService.closeAccount(acc.getAccountNumber());
        assertEquals(AccountStatus.CLOSED, closed.getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_bakiyeliAktifHesapKapatilamaz() {
        // R-7.2: Bakiye 0 degilse hesap kapatilamaz (Rapor: H-11)
        Account acc = accountService.createAccount("Ali", "STANDARD", 100.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(acc.getAccountNumber()));
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        accountService.freezeAccount(acc.getAccountNumber());
        Account closed = accountService.closeAccount(acc.getAccountNumber());
        assertEquals(AccountStatus.CLOSED, closed.getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_bakiyeliDondurulmusHesapKapatilamaz() {
        // R-7.2: Bakiyeli FROZEN hesap kapatilamaz (Rapor: H-11)
        Account acc = accountService.createAccount("Ali", "STANDARD", 100.0);
        accountService.freezeAccount(acc.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(acc.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        accountService.closeAccount(acc.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(acc.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapDondurulamaz() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        accountService.closeAccount(acc.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(acc.getAccountNumber()));
    }

    @Test
    void hesap_kapaliHesapTekrarKapatilamaz() {
        Account acc = accountService.createAccount("Ali", "STANDARD", 0.0);
        accountService.closeAccount(acc.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(acc.getAccountNumber()));
    }

    // ===================== KARAR TABLOSU — TRANSFER =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        Account src = accountService.createAccount("Ali", "STANDARD", 1000.0);
        Account dst = accountService.createAccount("Veli", "STANDARD", 200.0);
        accountService.transfer(src.getAccountNumber(), dst.getAccountNumber(), 300.0);
        assertEquals(700.0, accountService.getAccount(src.getAccountNumber()).getBalance(), 0.001);
        assertEquals(500.0, accountService.getAccount(dst.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        Account src = accountService.createAccount("Ali", "STANDARD", 1000.0);
        Account dst = accountService.createAccount("Veli", "STANDARD", 200.0);
        accountService.freezeAccount(src.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(src.getAccountNumber(), dst.getAccountNumber(), 300.0));
    }

    @Tag("hata")
    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        // R-4.3: Hedef hesap FROZEN ise transfer reddedilmeli (Rapor: H-08)
        Account src = accountService.createAccount("Ali", "STANDARD", 1000.0);
        Account dst = accountService.createAccount("Veli", "STANDARD", 200.0);
        accountService.freezeAccount(dst.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(src.getAccountNumber(), dst.getAccountNumber(), 300.0));
    }

    @Tag("hata")
    @Test
    void transfer_ayniHesap_reddedilmeli() {
        // R-4.4: Ayni hesaba transfer reddedilmeli (Rapor: H-09)
        Account src = accountService.createAccount("Ali", "STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(src.getAccountNumber(), src.getAccountNumber(), 100.0));
    }

    @Test
    void transfer_yetersizBakiye_reddedilmeli() {
        Account src = accountService.createAccount("Ali", "STANDARD", 100.0);
        Account dst = accountService.createAccount("Veli", "STANDARD", 200.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.transfer(src.getAccountNumber(), dst.getAccountNumber(), 150.0));
    }

    @Test
    void transfer_tamBakiye_basarili() {
        Account src = accountService.createAccount("Ali", "STANDARD", 500.0);
        Account dst = accountService.createAccount("Veli", "STANDARD", 100.0);
        accountService.transfer(src.getAccountNumber(), dst.getAccountNumber(), 500.0);
        assertEquals(0.0, accountService.getAccount(src.getAccountNumber()).getBalance(), 0.001);
        assertEquals(600.0, accountService.getAccount(dst.getAccountNumber()).getBalance(), 0.001);
    }
}