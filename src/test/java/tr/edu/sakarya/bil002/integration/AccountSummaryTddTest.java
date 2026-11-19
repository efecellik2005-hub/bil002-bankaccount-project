package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

@SpringBootTest
@AutoConfigureMockMvc
class AccountSummaryTddTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Test
    void summary_yatirmaCekmeVeIslemSayilariniDonmeli() throws Exception {
        Account account = accountService.createAccount("TDD Kullanıcısı", "STANDARD", 1000.0);
        accountService.deposit(account.getAccountNumber(), 300.0);
        accountService.withdraw(account.getAccountNumber(), 200.0);

        mockMvc.perform(get("/api/accounts/{no}/summary", account.getAccountNumber()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(300.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(200.0))
                .andExpect(jsonPath("$.transactionCount").value(2));
    }
}
