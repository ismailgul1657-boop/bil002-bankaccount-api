package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;

import tr.edu.sakarya.bil002.dto.AccountCreateRequest;
import tr.edu.sakarya.bil002.dto.DepositRequest;
import tr.edu.sakarya.bil002.dto.TransferRequest;
import tr.edu.sakarya.bil002.dto.WithdrawRequest;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.repository.AccountRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository accountRepository;

    private String createAccountViaApi(String owner, String type, Double balance) throws Exception {
        AccountCreateRequest req = new AccountCreateRequest(owner, type, balance);
        MvcResult result = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").isString())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("accountNumber").asText();
    }

    @Tag("hata")
    @Test
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        // R-10.2: Bulunamayan hesap icin 404 donmeli (Rapor: H-14)
        mockMvc.perform(get("/api/accounts/9999999999"))
                .andExpect(status().isNotFound());
    }

    @Tag("hata")
    @Test
    void accountRepository_ayniHesapNumarasi_engellenmeli() {
        // R-1.5: Hesap numarasi unique olmali (Rapor: H-15)
        Account a1 = new Account("1111111111", "Ali", "STANDARD", 0.0);
        Account a2 = new Account("1111111111", "Veli", "STANDARD", 0.0);
        accountRepository.saveAndFlush(a1);
        assertThrows(DataIntegrityViolationException.class, () -> accountRepository.saveAndFlush(a2));
    }

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        String accNo = createAccountViaApi("Deniz", "STANDARD", 250.0);
        mockMvc.perform(get("/api/accounts/" + accNo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerName").value("Deniz"))
                .andExpect(jsonPath("$.balance").value(250.0));
    }

    @Test
    void createAccount_gecersizIstek_400Donmeli() throws Exception {
        AccountCreateRequest req = new AccountCreateRequest("", "STANDARD", 0.0);
        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllAccounts_200Donmeli() throws Exception {
        createAccountViaApi("Ece", "PREMIUM", 100.0);
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        String accNo = createAccountViaApi("Kaan", "STANDARD", 100.0);
        mockMvc.perform(post("/api/accounts/" + accNo + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DepositRequest(200.0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(300.0));
    }

    @Test
    void deposit_hataDurumlari_dogruHttpKodlari() throws Exception {
        String accNo = createAccountViaApi("Mert", "STANDARD", 100.0);
        mockMvc.perform(post("/api/accounts/" + accNo + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/accounts/" + accNo + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bozuk"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/accounts/9999999999/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DepositRequest(50.0))))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/accounts/" + accNo + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DepositRequest(15_000.0))))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void withdraw_veDurumDegisiklikleri_200Ve409Ve422() throws Exception {
        String accNo = createAccountViaApi("Selin", "STANDARD", 12_000.0);
        mockMvc.perform(post("/api/accounts/" + accNo + "/interest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(12_030.0));
        mockMvc.perform(post("/api/accounts/" + accNo + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WithdrawRequest(1_000.0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(11_030.0));
        mockMvc.perform(post("/api/accounts/" + accNo + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WithdrawRequest(20_000.0))))
                .andExpect(status().isUnprocessableEntity());
        mockMvc.perform(post("/api/accounts/" + accNo + "/freeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));
        mockMvc.perform(post("/api/accounts/" + accNo + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DepositRequest(10.0))))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/accounts/" + accNo + "/unfreeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        String zeroAcc = createAccountViaApi("Bora", "STANDARD", 0.0);
        mockMvc.perform(post("/api/accounts/" + zeroAcc + "/close"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void transfer_veIslemGecmisi_200Donmeli() throws Exception {
        String src = createAccountViaApi("Ada", "STANDARD", 500.0);
        String dst = createAccountViaApi("Emre", "STANDARD", 100.0);
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TransferRequest(src, dst, 200.0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.fromAccount").value(src))
                .andExpect(jsonPath("$.toAccount").value(dst))
                .andExpect(jsonPath("$.amount").value(200.0));
        mockMvc.perform(get("/api/accounts/" + src + "/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/transactions/" + dst))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new TransferRequest("", dst, 10.0))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bulunamayanEndpoint_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/olmayan-endpoint"))
                .andExpect(status().isNotFound());
    }
}