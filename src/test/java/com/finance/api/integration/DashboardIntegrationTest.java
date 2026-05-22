package com.finance.api.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.api.dto.request.CreateTransactionRequest;
import com.finance.api.dto.request.LoginRequest;
import com.finance.api.dto.request.RegisterRequest;
import com.finance.api.dto.response.DashboardSummaryResponse;
import com.finance.api.dto.response.TransactionResponse;
import com.finance.api.integration.testcontainers.PostgreSQLContainerConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DashboardIntegrationTest extends PostgreSQLContainerConfig {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private String accessToken;
    
    @BeforeEach
    void setUp() throws Exception {
        var registerRequest = new RegisterRequest("John Doe", "john@example.com", "password123");
        
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest))
                .with(csrf()))
            .andExpect(status().isOk());
        
        var loginRequest = new LoginRequest("john@example.com", "password123");
        var loginResult = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest))
                .with(csrf()))
            .andExpect(status().isOk())
            .andReturn();
        
        var response = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        accessToken = response.get("accessToken").asText();
    }
    
    @Test
    void shouldGetDashboardSummary() throws Exception {
        var response = mockMvc.perform(get("/api/v1/dashboard/summary")
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk())
            .andReturn();
        
        var dashboard = objectMapper.readValue(
            response.getResponse().getContentAsString(),
            DashboardSummaryResponse.class
        );
        
        assertNotNull(dashboard);
        assertNotNull(dashboard.currentBalance());
        assertNotNull(dashboard.totalIncome());
        assertNotNull(dashboard.totalExpense());
    }
    
    @Test
    void shouldGetMonthlySummary() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard/monthly")
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }
}