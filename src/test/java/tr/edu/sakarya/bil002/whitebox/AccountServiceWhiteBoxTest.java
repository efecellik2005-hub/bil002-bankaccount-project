package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.AccountRepository;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;

@SpringBootTest
class AccountServiceWhiteBoxTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void temizle() {
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @Tag("hata")
    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        Account account = accountService.createAccount("Ali", "STANDARD", 1000.0);
        assertEquals(1002.50,
                accountService.calculateInterest(account.getAccountNumber()).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void calculateInterest_premiumHesap_dogruFaizVeYuvarlama() {
        Account account = accountService.createAccount("Ayşe", "PREMIUM", 1000.0);
        assertEquals(1004.17,
                accountService.calculateInterest(account.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimitKontrol_standartTamSinir() {
        Account account = accountService.createAccount("Ali", "STANDARD", 6000.0);
        assertEquals(1000.0,
                accountService.withdraw(account.getAccountNumber(), 5000.0).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_gunlukLimitKontrol_premiumTamSinir() {
        Account account = accountService.createAccount("Ayşe", "PREMIUM", 21_000.0);
        assertEquals(1000.0,
                accountService.withdraw(account.getAccountNumber(), 20_000.0).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesap_islemReddedilmeli() {
        Account account = accountService.createAccount("Can", "STANDARD", 1000.0);
        accountService.freezeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(account.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void withdraw_oncekiGunKaydiBugununLimitineDahilEdilmemeli() {
        Account account = accountService.createAccount("Deniz", "STANDARD", 1000.0);
        Transaction old = new Transaction(account.getAccountNumber(), TransactionType.WITHDRAWAL,
                5000.0, 1000.0, "Dünkü çekim", TransactionStatus.SUCCESS);
        old.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.save(old);
        assertEquals(900.0,
                accountService.withdraw(account.getAccountNumber(), 100.0).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void deposit_reddedilenDeneme_failedKaydiOlusturmali() {
        Account account = accountService.createAccount("Ece", "STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(account.getAccountNumber(), -1.0));
        assertTrue(accountService.getTransactionHistory(account.getAccountNumber()).stream()
                .anyMatch(transaction -> transaction.getStatus() == TransactionStatus.FAILED));
    }

    @Test
    void createAccount_nullBakiye_sifirKabulEdilir() {
        Account account = accountService.createAccount("Fatma", "STANDARD", null);
        assertEquals(0.0, account.getBalance(), 0.001);
    }

    @Test
    void createAccount_bosAd_reddedilir() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("   ", "STANDARD", 0.0));
    }

    @Test
    void createAccount_gecersizTur_reddedilir() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Gül", "standard", 0.0));
    }

    @Test
    void createAccount_hesapNumarasiOnHanelidir() {
        Account account = accountService.createAccount("Hale", "STANDARD", 0.0);
        assertTrue(account.getAccountNumber().matches("[1-9][0-9]{9}"));
    }

    @Test
    void getSummary_islemYoksaSifirDoner() {
        Account account = accountService.createAccount("Işıl", "STANDARD", 0.0);
        assertEquals(0, accountService.getSummary(account.getAccountNumber()).getTransactionCount());
        assertEquals(0.0, accountService.getSummary(account.getAccountNumber()).getTotalDeposited(), 0.001);
    }

    @Test
    void getHistory_enYeniIslemIlkSiradadir() {
        Account account = accountService.createAccount("Jale", "STANDARD", 1000.0);
        accountService.deposit(account.getAccountNumber(), 10.0);
        accountService.withdraw(account.getAccountNumber(), 5.0);
        assertEquals(TransactionType.WITHDRAWAL,
                accountService.getTransactionHistory(account.getAccountNumber()).get(0).getType());
    }
}
