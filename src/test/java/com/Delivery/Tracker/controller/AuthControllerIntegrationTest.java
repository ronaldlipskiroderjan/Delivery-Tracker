package com.Delivery.Tracker.controller;

import com.Delivery.Tracker.dto.request.RegisterRequestDTO;
import com.Delivery.Tracker.dto.response.TokenResponseDTO;
import com.Delivery.Tracker.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerIntegrationTest {

    private static final String PASSWORD = "senha-segura";
    private static final String ADD_DELIVERER = "/v1/auth/register/deliverer/existing-customer";
    private static final String ADD_CUSTOMER = "/v1/auth/register/customer/existing-deliverer";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Test
    void registersCustomer() throws Exception {
        mockMvc.perform(post("/v1/auth/register/customer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("Cliente", "cliente@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.expirationTime").value(3_600_000));
    }

    @Test
    void registersDeliverer() throws Exception {
        mockMvc.perform(post("/v1/auth/register/deliverer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody("Entregador", "entregador@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void addsDelivererProfileToExistingCustomer() throws Exception {
        TokenResponseDTO token = authService.register(
                new RegisterRequestDTO("Cliente", "cliente@example.com", PASSWORD));

        mockMvc.perform(post(ADD_DELIVERER)
                        .header("Authorization", "Bearer " + token.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("cliente@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void addsCustomerProfileToExistingDeliverer() throws Exception {
        TokenResponseDTO token = authService.registerDeliverer(
                new RegisterRequestDTO("Entregador", "entregador@example.com", PASSWORD));

        mockMvc.perform(post(ADD_CUSTOMER)
                        .header("Authorization", "Bearer " + token.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("entregador@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {ADD_DELIVERER, ADD_CUSTOMER})
    void rejectsProfileChangesWithoutAValidJwt(String path) throws Exception {
        mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("cliente@example.com")))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post(path)
                        .header("Authorization", "Bearer invalid-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("cliente@example.com")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsProfileChangesForTheWrongRole() throws Exception {
        TokenResponseDTO customerToken = authService.register(
                new RegisterRequestDTO("Cliente", "cliente@example.com", PASSWORD));
        TokenResponseDTO delivererToken = authService.registerDeliverer(
                new RegisterRequestDTO("Entregador", "entregador@example.com", PASSWORD));

        mockMvc.perform(post(ADD_CUSTOMER)
                        .header("Authorization", "Bearer " + customerToken.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("cliente@example.com")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post(ADD_DELIVERER)
                        .header("Authorization", "Bearer " + delivererToken.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("entregador@example.com")))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsProfileChangesForAnotherAccountWithTheSameRole() throws Exception {
        TokenResponseDTO token = authService.register(
                new RegisterRequestDTO("Cliente", "cliente@example.com", PASSWORD));
        authService.register(new RegisterRequestDTO("Outro cliente", "outro@example.com", PASSWORD));

        mockMvc.perform(post(ADD_DELIVERER)
                        .header("Authorization", "Bearer " + token.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("outro@example.com")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void logsInAndRefreshesAuthenticatedToken() throws Exception {
        TokenResponseDTO tokenResponse = authService.register(
                new RegisterRequestDTO("Cliente", "cliente@example.com", PASSWORD));

        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("cliente@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        mockMvc.perform(post("/v1/auth/refresh"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/v1/auth/refresh")
                        .header("Authorization", "Bearer " + tokenResponse.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void returnsBadRequestForInvalidCredentials() throws Exception {
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("inexistente@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid credentials."))
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void reportsAllMissingAndBlankRegistrationFieldsInEnglish() throws Exception {
        mockMvc.perform(post("/v1/auth/register/customer")
                        .header("Accept-Language", "pt-BR")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "email": " "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(
                        "email: must not be blank, name: must not be blank, password: must not be blank"));
    }

    @Test
    void returnsBadRequestForMissingBody() throws Exception {
        mockMvc.perform(post("/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("A valid JSON request body is required."));
    }

    private String registerBody(String name, String email) {
        return """
                {
                  "name": "%s",
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(name, email, PASSWORD);
    }

    private String loginBody(String email) {
        return """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(email, PASSWORD);
    }
}
