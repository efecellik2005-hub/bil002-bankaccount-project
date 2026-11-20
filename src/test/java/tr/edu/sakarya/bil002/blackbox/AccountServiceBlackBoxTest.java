package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.repository.AccountRepository;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;

@SpringBootTest
class AccountServiceBlackBoxTest {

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

    private Account hesap(String type, double balance) {
        return accountService.createAccount("Test Kullanıcısı", type, balance);
    }

    @Test
    void deposit_gecerliMiktar_basarili() {
        Account account = hesap("STANDARD", 100.0);
        assertEquals(150.0, accountService.deposit(account.getAccountNumber(), 50.0).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void deposit_sifirMiktar_reddedilmeli() {
        Account account = hesap("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(account.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        Account account = hesap("STANDARD", 100.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(account.getAccountNumber(), -0.01));
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        Account account = hesap("STANDARD", 100.0);
        accountService.freezeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(account.getAccountNumber(), 10.0));
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        Account account = hesap("STANDARD", 0.0);
        accountService.closeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(account.getAccountNumber(), 10.0));
    }

    @Tag("hata")
    @Test
    void deposit_sifirTL_sinirDegeri() {
        Account account = hesap("STANDARD", 10.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(account.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        Account account = hesap("STANDARD", 0.0);
        assertEquals(0.01, accountService.deposit(account.getAccountNumber(), 0.01).getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        Account account = hesap("STANDARD", 0.0);
        assertEquals(10_000.0,
                accountService.deposit(account.getAccountNumber(), 10_000.0).getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimumuAsan_10000Virgul01TL() {
        Account account = hesap("STANDARD", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(account.getAccountNumber(), 10_000.01));
    }

    @Test
    void deposit_premiumMaksimum_50000TL() {
        Account account = hesap("PREMIUM", 0.0);
        assertEquals(50_000.0,
                accountService.deposit(account.getAccountNumber(), 50_000.0).getBalance(), 0.001);
    }

    @Test
    void deposit_premiumMaksimumuAsan_50000Virgul01TL() {
        Account account = hesap("PREMIUM", 0.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(account.getAccountNumber(), 50_000.01));
    }

    @Tag("hata")
    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        Account account = hesap("STANDARD", 500.0);
        assertEquals(0.0,
                accountService.withdraw(account.getAccountNumber(), 500.0).getBalance(), 0.001);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        Account account = hesap("STANDARD", 500.0);
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(account.getAccountNumber(), 500.01));
    }

    @Test
    void hesap_aktiftenDonduruldu() {
        Account account = hesap("STANDARD", 0.0);
        assertEquals(AccountStatus.FROZEN,
                accountService.freezeAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_donduruldutanAktife() {
        Account account = hesap("STANDARD", 0.0);
        accountService.freezeAccount(account.getAccountNumber());
        assertEquals(AccountStatus.ACTIVE,
                accountService.unfreezeAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_aktiftenKapali() {
        Account account = hesap("STANDARD", 0.0);
        assertEquals(AccountStatus.CLOSED,
                accountService.closeAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        Account account = hesap("STANDARD", 0.0);
        accountService.closeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(account.getAccountNumber()));
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        Account account = hesap("STANDARD", 0.0);
        accountService.freezeAccount(account.getAccountNumber());
        assertEquals(AccountStatus.CLOSED,
                accountService.closeAccount(account.getAccountNumber()).getStatus());
    }

    @Test
    void transfer_ikisiDeAktif_basarili() {
        Account source = hesap("STANDARD", 1000.0);
        Account target = hesap("STANDARD", 100.0);
        accountService.transfer(source.getAccountNumber(), target.getAccountNumber(), 250.0);
        assertEquals(750.0, accountService.getAccount(source.getAccountNumber()).getBalance(), 0.001);
        assertEquals(350.0, accountService.getAccount(target.getAccountNumber()).getBalance(), 0.001);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        Account source = hesap("STANDARD", 1000.0);
        Account target = hesap("STANDARD", 100.0);
        accountService.freezeAccount(source.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(source.getAccountNumber(), target.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        Account source = hesap("STANDARD", 1000.0);
        Account target = hesap("STANDARD", 100.0);
        accountService.freezeAccount(target.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(source.getAccountNumber(), target.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void transfer_ayniHesap_reddedilmeli() {
        Account account = hesap("STANDARD", 1000.0);
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(account.getAccountNumber(), account.getAccountNumber(), 100.0));
    }

    @Tag("hata")
    @Test
    void createAccount_negatifBaslangicBakiyesi_reddedilmeli() {
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Ayşe", "STANDARD", -0.01));
    }

    @Tag("hata")
    @Test
    void hesap_zatenDondurulmuskenTekrarDondurma_reddedilmeli() {
        Account account = hesap("STANDARD", 0.0);
        accountService.freezeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(account.getAccountNumber()));
    }

    @Tag("hata")
    @Test
    void hesap_bakiyesiVarkenKapatma_reddedilmeli() {
        Account account = hesap("STANDARD", 25.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(account.getAccountNumber()));
    }

    @Test
    void hesap_aktifkenCozme_reddedilmeli() {
        Account account = hesap("STANDARD", 0.0);
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(account.getAccountNumber()));
    }

    @Tag("hata")
    @Test
    void hesap_dondurulmusVeBakiyeliykenKapatma_reddedilmeli() {
        Account account = hesap("STANDARD", 1.0);
        accountService.freezeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(account.getAccountNumber()));
    }

    @Test
    void hesap_kapaliykenDondurma_reddedilmeli() {
        Account account = hesap("STANDARD", 0.0);
        accountService.closeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(account.getAccountNumber()));
    }

    @Test
    void hesap_kapaliykenTekrarKapatma_reddedilmeli() {
        Account account = hesap("STANDARD", 0.0);
        accountService.closeAccount(account.getAccountNumber());
        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(account.getAccountNumber()));
    }
}
