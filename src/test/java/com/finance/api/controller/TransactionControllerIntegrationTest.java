package com.finance.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.api.dto.request.CreateCategoryRequest;
import com.finance.api.dto.request.CreateTransactionRequest;
import com.finance.api.dto.request.LoginRequest;
import com.finance.api.dto.request.RegisterRequest;
import com.finance.api.entity.Category;
import com.finance.api.entity.Transaction;
import com.finance.api.entity.User;
import com.finance.api.repository.CategoryRepository;
import com.finance.api.repository.TransactionRepository;
import com.finance.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TransactionControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    private String accessToken;
    private UUID userId;
    private UUID categoryId;
    
    @BeforeEach
    void setUp() throws Exception {
        userRepository.deleteAll();
        transactionRepository.deleteAll();
        categoryRepository.deleteAll();
        
        var user = User.builder()
            .name("John Doe")
            .email("john@example.com")
            .password(passwordEncoder.encode("password123"))
            .role(User.Role.USER)
            .build();
        
        user = userRepository.save(user);
        userId = user.getId();
        
        var category = Category.builder()
            .name("Test Category")
            .type(Category.Type.EXPENSE)
            .color("#FF5733")
            .userId(userId)
            .isDefault(false)
            .build();
        
        category = categoryRepository.save(category);
        categoryId = category.getId();
        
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
    void shouldCreateTransaction_WhenValidRequest() throws Exception {
        var request = new CreateTransactionRequest(
            "Test transaction",
            new BigDecimal("100.00"),
            Transaction.Type.EXPENSE,
            LocalDate.now(),
            categoryId,
            "Notes"
        );
        
        mockMvc.perform(post("/api/v1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .header("Authorization", "Bearer " + accessToken)
                .with(csrf()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.description").value("Test transaction"))
            .andExpect(jsonPath("$.amount").value(100.00))
            .andExpect(jsonPath("$.type").value("EXPENSE"));
    }
    
    @Test
    void shouldListTransactions_WhenUserHasTransactions() throws Exception {
        var transaction = Transaction.builder()
            .description("Test")
            .amount(new BigDecimal("50.00"))
            .type(Transaction.Type.INCOME)
            .date(LocalDate.now())
            .userId(userId)
            .build();
        
        transactionRepository.save(transaction);
        
        mockMvc.perform(get("/api/v1/transactions")
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.totalPages").value(1));
    }
    
    @Test
    void shouldGetTransaction_WhenExists() throws Exception {
        var transaction = Transaction.builder()
            .description("Test")
            .amount(new BigDecimal("50.00"))
            .type(Transaction.Type.INCOME)
            .date(LocalDate.now())
            .userId(userId)
            .build();
        
        transaction = transactionRepository.save(transaction);
        
        mockMvc.perform(get("/api/v1/transactions/{id}", transaction.getId())
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.description").value("Test"));
    }
    
    @Test
    void shouldDeleteTransaction_WhenExists() throws Exception {
        var transaction = Transaction.builder()
            .description("Test")
            .amount(new BigDecimal("50.00"))
            .type(Transaction.Type.INCOME)
            .date(LocalDate.now())
            .userId(userId)
            .build();
        
        transaction = transactionRepository.save(transaction);
        
        mockMvc.perform(delete("/api/v1/transactions/{id}", transaction.getId())
                .header("Authorization", "Bearer " + accessToken)
                .with(csrf()))
            .andExpect(status().isNoContent());
    }
}