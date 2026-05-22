package com.finance.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.api.dto.request.LoginRequest;
import com.finance.api.dto.request.RegisterRequest;
import com.finance.api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private UserRepository userRepository;
    
    private String testEmail;
    private String testPassword;
    
    @BeforeEach
    void setUp() {
        testEmail = "test" + System.currentTimeMillis() + "@example.com";
        testPassword = "password123";
        
        userRepository.deleteAll();
    }
    
    @Test
    void shouldRegisterUser_WhenValidRequest() throws Exception {
        var request = new RegisterRequest("John Doe", testEmail, testPassword);
        
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").exists())
            .andExpect(jsonPath("$.refreshToken").exists())
            .andExpect(jsonPath("$.user.name").value("John Doe"))
            .andExpect(jsonPath("$.user.email").value(testEmail));
    }
    
    @Test
    void shouldReturnError_WhenEmailAlreadyExists() throws Exception {
        var request = new RegisterRequest("John Doe", testEmail, testPassword);
        
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .with(csrf()))
            .andExpect(status().isOk());
        
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
                .with(csrf()))
            .andExpect(status().is4xxClientError());
    }
    
    @Test
    void shouldLogin_WhenValidCredentials() throws Exception {
        var registerRequest = new RegisterRequest("John Doe", testEmail, testPassword);
        
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest))
                .with(csrf()))
            .andExpect(status().isOk());
        
        var loginRequest = new LoginRequest(testEmail, testPassword);
        
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest))
                .with(csrf()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").exists())
            .andExpect(jsonPath("$.refreshToken").exists());
    }
    
    @Test
    void shouldReturnError_WhenInvalidCredentials() throws Exception {
        var loginRequest = new LoginRequest(testEmail, "wrongpassword");
        
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest))
                .with(csrf()))
            .andExpect(status().is4xxClientError());
    }
}