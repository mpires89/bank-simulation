package com.mpires.banksimulation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mpires.banksimulation.dto.EventRequest;
import com.mpires.banksimulation.entity.Account;
import com.mpires.banksimulation.enums.EventType;
import com.mpires.banksimulation.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class BankControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository repository;

    @BeforeEach
    public void setup() {
        repository.deleteAll();
    }

    @Test
    public void testGetBalance_AccountNotFound() throws Exception {
        mockMvc.perform(get("/balance")
                        .param("account_id", "1234"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("0"));
    }

    @Test
    public void testGetBalance_Success() throws Exception {
        repository.save(new Account("100", 20));

        mockMvc.perform(get("/balance")
                        .param("account_id", "100"))
                .andExpect(status().isOk())
                .andExpect(content().string("20"));
    }

    @Test
    public void testProcessEvent_DepositNewAccount() throws Exception {
        EventRequest request = new EventRequest(EventType.DEPOSIT, "100", null, 10);
        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.destination.id").value("100"))
                .andExpect(jsonPath("$.destination.balance").value(10));

        Account savedAccount = repository.findById("100").orElse(null);
        assertEquals(10, savedAccount.getBalance());
    }

    @Test
    public void testProcessEvent_TransferSuccess() throws Exception {
        repository.save(new Account("100", 15));

        EventRequest request = new EventRequest(EventType.TRANSFER, "300", "100", 15);
        String jsonRequest = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/event")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.origin.id").value("100"))
                .andExpect(jsonPath("$.origin.balance").value(0))
                .andExpect(jsonPath("$.destination.id").value("300"))
                .andExpect(jsonPath("$.destination.balance").value(15));

        assertEquals(0, repository.findById("100").get().getBalance());
        assertEquals(15, repository.findById("300").get().getBalance());
    }

    @Test
    public void testReset_Success() throws Exception {
        repository.save(new Account("100", 20));

        mockMvc.perform(post("/reset"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));

        assertEquals(0, repository.count());
    }
}