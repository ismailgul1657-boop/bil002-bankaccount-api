package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

@ExtendWith(SpringExtension.class)
@SpringBootTest
class TransactionServiceWhiteBoxTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void record_veGetHistory_dogruKaydedilmeli() {
        Account acc = accountService.createAccount("Emir", "STANDARD", 500.0);
        transactionService.record(acc, TransactionType.DEPOSIT, 100.0, "Test yatirma");
        List<Transaction> history = transactionService.getHistory(acc.getAccountNumber());
        assertEquals(1, history.size());
        assertEquals(TransactionType.DEPOSIT, history.get(0).getType());
        assertEquals(TransactionStatus.SUCCESS, history.get(0).getStatus());
        assertEquals(100.0, history.get(0).getAmount(), 0.001);
    }

    @Test
    void getDailyWithdrawalTotal_sadeceBasariliCekimleriToplamali() {
        Account acc = accountService.createAccount("Seda", "STANDARD", 5_000.0);
        transactionService.record(acc, TransactionType.WITHDRAWAL, 200.0, "Basarili cekim");
        transactionService.record(acc, TransactionType.DEPOSIT, 500.0, "Yatirma");
        Transaction failed = new Transaction(
                acc.getAccountNumber(), TransactionType.WITHDRAWAL, 999.0, 5_000.0,
                "Basarisiz cekim", TransactionStatus.FAILED);
        transactionRepository.saveAndFlush(failed);

        assertEquals(200.0, transactionService.getDailyWithdrawalTotal(acc.getAccountNumber()), 0.001);
    }

    @Tag("hata")
    @Test
    void getDailyWithdrawalTotal_dunkuCekimDahilEdilmemeli() {
        // R-3.5, G-6: Gunluk cekim limiti sadece bugunu saymali (Rapor: H-13)
        Account acc = accountService.createAccount("Ali", "STANDARD", 10_000.0);
        Transaction yesterday = new Transaction(
                acc.getAccountNumber(), TransactionType.WITHDRAWAL, 4_000.0, 6_000.0,
                "Dunku cekim", TransactionStatus.SUCCESS);
        yesterday.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.saveAndFlush(yesterday);

        assertEquals(0.0, transactionService.getDailyWithdrawalTotal(acc.getAccountNumber()), 0.001);
    }
}