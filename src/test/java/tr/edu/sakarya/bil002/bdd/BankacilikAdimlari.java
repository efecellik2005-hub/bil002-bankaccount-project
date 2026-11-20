package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.AccountRepository;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;

public class BankacilikAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private final Map<String, Account> accounts = new HashMap<>();
    private Exception error;

    @Before
    public void temizle() {
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
        accounts.clear();
        error = null;
    }

    @Given("{word} adlı {word} türünde {double} TL bakiyeli aktif hesap")
    public void aktifHesap(String alias, String type, double balance) {
        accounts.put(alias, accountService.createAccount(alias, type, balance));
    }

    @Given("{word} hesabı dondurulmuş")
    public void hesapDondurulmus(String alias) {
        accountService.freezeAccount(no(alias));
    }

    @Given("{word} hesabı kapatılmış")
    public void hesapKapatilmis(String alias) {
        accountService.closeAccount(no(alias));
    }

    @When("{word} hesabına {double} TL yatırılmaya çalışılır")
    public void paraYatir(String alias, double amount) {
        try {
            accountService.deposit(no(alias), amount);
        } catch (Exception exception) {
            error = exception;
        }
    }

    @When("{word} hesabından {double} TL çekilmeye çalışılır")
    public void paraCek(String alias, double amount) {
        try {
            accountService.withdraw(no(alias), amount);
        } catch (Exception exception) {
            error = exception;
        }
    }

    @When("{word} hesabından {word} hesabına {double} TL transfer edilmeye çalışılır")
    public void transfer(String source, String target, double amount) {
        try {
            accountService.transfer(no(source), no(target), amount);
        } catch (Exception exception) {
            error = exception;
        }
    }

    @When("{word} hesabı dondurulur")
    public void dondur(String alias) {
        try {
            accountService.freezeAccount(no(alias));
        } catch (Exception exception) {
            error = exception;
        }
    }

    @When("{word} hesabının dondurması kaldırılır")
    public void dondurmayiKaldir(String alias) {
        try {
            accountService.unfreezeAccount(no(alias));
        } catch (Exception exception) {
            error = exception;
        }
    }

    @When("{word} hesabı kapatılmaya çalışılır")
    public void kapat(String alias) {
        try {
            accountService.closeAccount(no(alias));
        } catch (Exception exception) {
            error = exception;
        }
    }

    @When("{word} hesabına faiz uygulanmaya çalışılır")
    public void faizUygula(String alias) {
        try {
            accountService.calculateInterest(no(alias));
        } catch (Exception exception) {
            error = exception;
        }
    }

    @Then("işlem başarılı olmalı")
    public void islemBasarili() {
        assertEquals(null, error, "İşlem beklenmedik biçimde reddedildi");
    }

    @Then("işlem reddedilmeli")
    public void islemReddedilmeli() {
        assertNotNull(error, "İşlemin reddedilmesi bekleniyordu");
    }

    @Then("{word} hesabının bakiyesi {double} TL olmalı")
    public void bakiye(String alias, double expected) {
        assertEquals(expected, accountService.getAccount(no(alias)).getBalance(), 0.001);
    }

    @Then("{word} hesabının durumu {word} olmalı")
    public void durum(String alias, String expected) {
        assertEquals(AccountStatus.valueOf(expected), accountService.getAccount(no(alias)).getStatus());
    }

    @Then("{word} hesabının geçmişinde {word} kaydı olmalı")
    public void kayit(String alias, String type) {
        assertTrue(accountService.getTransactionHistory(no(alias)).stream()
                .anyMatch(transaction -> transaction.getType() == TransactionType.valueOf(type)));
    }

    private String no(String alias) {
        return accounts.get(alias).getAccountNumber();
    }
}
