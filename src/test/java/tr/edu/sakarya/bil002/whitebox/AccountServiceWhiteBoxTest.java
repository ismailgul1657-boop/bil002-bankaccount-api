package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Test
    void findAndGetAccount_dallari() {
        Account acc = accountService.createAccount("Ayse", "STANDARD", 50.0);
        assertTrue(accountService.findAccount(acc.getAccountNumber()).isPresent());
        assertTrue(accountService.findAccount("9999999999").isEmpty());
        assertEquals(acc.getAccountNumber(), accountService.getAccount(acc.getAccountNumber()).getAccountNumber());
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount("9999999999"));
        assertTrue(accountService.getAllAccounts().size() >= 1);
    }

    @Test
    void deposit_nullVeNegatif_reddedilmeli() {
        Account acc = accountService.createAccount("Ayse", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(acc.getAccountNumber(), null));
        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(acc.getAccountNumber(), -10.0));
    }

    @Test
    void withdraw_nullSifirNegatif_reddedilmeli() {
        Account acc = accountService.createAccount("Ayse", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(acc.getAccountNumber(), null));
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(acc.getAccountNumber(), 0.0));
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(acc.getAccountNumber(), -5.0));
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        Account acc = accountService.createAccount("Ayse", "STANDARD", 10_000.0);
        accountService.withdraw(acc.getAccountNumber(), 5_000.0);
        assertEquals(5_000.0, transactionService.getDailyWithdrawalTotal(acc.getAccountNumber()), 0.001);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(acc.getAccountNumber(), 0.01));
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        Account acc = accountService.createAccount("Mehmet", "PREMIUM", 30_000.0);
        accountService.withdraw(acc.getAccountNumber(), 15_000.0);
        assertEquals(15_000.0, transactionService.getDailyWithdrawalTotal(acc.getAccountNumber()), 0.001);
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(acc.getAccountNumber(), 6_000.0));
    }

    @Tag("hata")
    @Test
    void withdraw_gunlukLimitTamSinir_premium_izinVerilmeli() {
        // R-3.5: PREMIUM gunluk tam 20000 TL cekilebilmeli (Rapor: H-06)
        Account acc = accountService.createAccount("Mehmet", "PREMIUM", 30_000.0);
        Account updated = accountService.withdraw(acc.getAccountNumber(), 20_000.0);
        assertEquals(10_000.0, updated.getBalance(), 0.001);
    }

    @Test
    void transfer_gecersizTutarVeBulunamayanHesap() {
        Account src = accountService.createAccount("Ali", "STANDARD", 500.0);
        Account dst = accountService.createAccount("Veli", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(src.getAccountNumber(), dst.getAccountNumber(), null));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(src.getAccountNumber(), dst.getAccountNumber(), 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(src.getAccountNumber(), dst.getAccountNumber(), -5.0));
        assertThrows(AccountNotFoundException.class,
                () -> accountService.transfer("9999999999", dst.getAccountNumber(), 10.0));
        assertThrows(AccountNotFoundException.class,
                () -> accountService.transfer(src.getAccountNumber(), "9999999999", 10.0));
    }

    @Test
    void calculateInterest_tamSayiFaizVeDondurulmusHesap() {
        Account std = accountService.createAccount("Ali", "STANDARD", 12_000.0);
        Account stdAfter = accountService.calculateInterest(std.getAccountNumber());
        assertEquals(12_030.0, stdAfter.getBalance(), 0.001);

        Account prm = accountService.createAccount("Veli", "PREMIUM", 2_400.0);
        Account prmAfter = accountService.calculateInterest(prm.getAccountNumber());
        assertEquals(2_410.0, prmAfter.getBalance(), 0.001);

        accountService.freezeAccount(std.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(std.getAccountNumber()));
    }

    @Tag("hata")
    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        // R-8.3: 1000 * 0.03 / 12 = 2.50 (Rapor: H-12)
        Account acc = accountService.createAccount("Ali", "STANDARD", 1_000.0);
        Account updated = accountService.calculateInterest(acc.getAccountNumber());
        assertEquals(1_002.50, updated.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        // R-8.3: 1000 * 0.05 / 12 = 4.17 (Rapor: H-12)
        Account acc = accountService.createAccount("Veli", "PREMIUM", 1_000.0);
        Account updated = accountService.calculateInterest(acc.getAccountNumber());
        assertEquals(1_004.17, updated.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void calculateInterest_premiumHesap_kurusluFaiz() {
        // R-8.3: 2500.50 * 0.05 / 12 = 10.42 (Rapor: H-12)
        Account acc = accountService.createAccount("Can", "PREMIUM", 2_500.50);
        Account updated = accountService.calculateInterest(acc.getAccountNumber());
        assertEquals(2_510.92, updated.getBalance(), 0.001);
    }

    @Test
    void getTransactionHistory_bosDoluVeBulunamayan() {
        Account acc = accountService.createAccount("Zeynep", "STANDARD", 500.0);
        assertTrue(accountService.getTransactionHistory(acc.getAccountNumber()).isEmpty());
        accountService.deposit(acc.getAccountNumber(), 100.0);
        accountService.withdraw(acc.getAccountNumber(), 40.0);
        List<Transaction> history = accountService.getTransactionHistory(acc.getAccountNumber());
        assertEquals(2, history.size());
        assertEquals(TransactionType.WITHDRAWAL, history.get(0).getType());
        assertEquals(TransactionType.DEPOSIT, history.get(1).getType());
        assertThrows(AccountNotFoundException.class, () -> accountService.getTransactionHistory("9999999999"));
    }
}