package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.repository.AccountRepository;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;

@SpringBootTest
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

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

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\":\"Ali Veli\",\"accountType\":\"STANDARD\","
                                + "\"initialBalance\":100}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerName").value("Ali Veli"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createAccount_gecersizTur_400Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\":\"Ali\",\"accountType\":\"VIP\",\"initialBalance\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getAccounts_liste_200Donmeli() throws Exception {
        accountService.createAccount("Ayşe", "STANDARD", 0.0);
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ownerName").value("Ayşe"));
    }

    @Test
    void getAccount_bulunan_200Donmeli() throws Exception {
        Account account = accountService.createAccount("Bora", "STANDARD", 0.0);
        mockMvc.perform(get("/api/accounts/{no}", account.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(account.getAccountNumber()));
    }

    @Tag("hata")
    @Test
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/9999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        Account account = accountService.createAccount("Cem", "STANDARD", 100.0);
        mockMvc.perform(post("/api/accounts/{no}/deposit", account.getAccountNumber())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(150.0));
    }

    @Test
    void deposit_negatifTutar_400Donmeli() throws Exception {
        Account account = accountService.createAccount("Deniz", "STANDARD", 100.0);
        mockMvc.perform(post("/api/accounts/{no}/deposit", account.getAccountNumber())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void withdraw_gecerliTutar_200Donmeli() throws Exception {
        Account account = accountService.createAccount("Ece", "STANDARD", 500.0);
        mockMvc.perform(post("/api/accounts/{no}/withdraw", account.getAccountNumber())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":100}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(400.0));
    }

    @Test
    void withdraw_yetersizBakiye_422Donmeli() throws Exception {
        Account account = accountService.createAccount("Fırat", "STANDARD", 100.0);
        mockMvc.perform(post("/api/accounts/{no}/withdraw", account.getAccountNumber())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":101}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void freeze_aktifHesap_200Donmeli() throws Exception {
        Account account = accountService.createAccount("Gül", "STANDARD", 0.0);
        mockMvc.perform(post("/api/accounts/{no}/freeze", account.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));
    }

    @Test
    void freeze_kapaliHesap_409Donmeli() throws Exception {
        Account account = accountService.createAccount("Hale", "STANDARD", 0.0);
        accountService.closeAccount(account.getAccountNumber());
        mockMvc.perform(post("/api/accounts/{no}/freeze", account.getAccountNumber()))
                .andExpect(status().isConflict());
    }

    @Test
    void unfreeze_dondurulmusHesap_200Donmeli() throws Exception {
        Account account = accountService.createAccount("Işıl", "STANDARD", 0.0);
        accountService.freezeAccount(account.getAccountNumber());
        mockMvc.perform(post("/api/accounts/{no}/unfreeze", account.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void unfreeze_aktifHesap_409Donmeli() throws Exception {
        Account account = accountService.createAccount("Jale", "STANDARD", 0.0);
        mockMvc.perform(post("/api/accounts/{no}/unfreeze", account.getAccountNumber()))
                .andExpect(status().isConflict());
    }

    @Test
    void close_sifirBakiyeliHesap_200Donmeli() throws Exception {
        Account account = accountService.createAccount("Kaan", "STANDARD", 0.0);
        mockMvc.perform(post("/api/accounts/{no}/close", account.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Tag("hata")
    @Test
    void close_bakiyeliHesap_409Donmeli() throws Exception {
        Account account = accountService.createAccount("Lale", "STANDARD", 10.0);
        mockMvc.perform(post("/api/accounts/{no}/close", account.getAccountNumber()))
                .andExpect(status().isConflict());
    }

    @Tag("hata")
    @Test
    void interest_aktifHesap_200Donmeli() throws Exception {
        Account account = accountService.createAccount("Mert", "STANDARD", 1000.0);
        mockMvc.perform(post("/api/accounts/{no}/interest", account.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1002.5));
    }

    @Test
    void interest_dondurulmusHesap_409Donmeli() throws Exception {
        Account account = accountService.createAccount("Nehir", "STANDARD", 1000.0);
        accountService.freezeAccount(account.getAccountNumber());
        mockMvc.perform(post("/api/accounts/{no}/interest", account.getAccountNumber()))
                .andExpect(status().isConflict());
    }

    @Test
    void transactions_islemGecmisi_200Donmeli() throws Exception {
        Account account = accountService.createAccount("Oya", "STANDARD", 100.0);
        accountService.deposit(account.getAccountNumber(), 10.0);
        mockMvc.perform(get("/api/accounts/{no}/transactions", account.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"));
    }

    @Test
    void transactions_bulunamayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/transactions/9999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void transfer_gecerliIstek_200Donmeli() throws Exception {
        Account source = accountService.createAccount("Pelin", "STANDARD", 500.0);
        Account target = accountService.createAccount("Rana", "STANDARD", 100.0);
        String json = "{\"fromAccount\":\"" + source.getAccountNumber() + "\","
                + "\"toAccount\":\"" + target.getAccountNumber() + "\",\"amount\":100}";
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transfer başarılı"));
    }

    @Test
    void transfer_sifirTutar_400Donmeli() throws Exception {
        Account source = accountService.createAccount("Selin", "STANDARD", 500.0);
        Account target = accountService.createAccount("Tuna", "STANDARD", 100.0);
        String json = "{\"fromAccount\":\"" + source.getAccountNumber() + "\","
                + "\"toAccount\":\"" + target.getAccountNumber() + "\",\"amount\":0}";
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }
}
