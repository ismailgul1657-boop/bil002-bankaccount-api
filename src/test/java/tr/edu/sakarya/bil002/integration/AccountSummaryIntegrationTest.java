package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;

import tr.edu.sakarya.bil002.dto.AccountCreateRequest;
import tr.edu.sakarya.bil002.dto.DepositRequest;
import tr.edu.sakarya.bil002.dto.WithdrawRequest;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountSummaryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TransactionRepository transactionRepository;

    private String createAccount(String owner, double balance) throws Exception {
        AccountCreateRequest req = new AccountCreateRequest(owner, "STANDARD", balance);
        MvcResult res = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("accountNumber").asText();
    }

    @Test
    void getSummary_aktifHesap_dogruToplamlariDonmeli() throws Exception {
        String accNo = createAccount("TddMusteri", 100.0);
        mockMvc.perform(post("/api/accounts/" + accNo + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new DepositRequest(500.0))))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/accounts/" + accNo + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WithdrawRequest(200.0))))
                .andExpect(status().isOk());
        transactionRepository.saveAndFlush(new Transaction(
                accNo, TransactionType.WITHDRAWAL, 999.0, 400.0, "Basarisiz cekim", TransactionStatus.FAILED));

        mockMvc.perform(get("/api/accounts/" + accNo + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(accNo))
                .andExpect(jsonPath("$.totalDeposited").value(500.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(200.0))
                .andExpect(jsonPath("$.transactionCount").value(3));
    }

    @Test
    void getSummary_islemsizHesap_sifirToplamlariDonmeli() throws Exception {
        String accNo = createAccount("BosMusteri", 50.0);
        mockMvc.perform(get("/api/accounts/" + accNo + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(0.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(0.0))
                .andExpect(jsonPath("$.transactionCount").value(0));
    }

    @Test
    void getSummary_bulunamayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/9999999999/summary"))
                .andExpect(status().isNotFound());
    }
}
