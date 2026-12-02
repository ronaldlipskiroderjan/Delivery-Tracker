package com.Delivery.Tracker.service;

import com.Delivery.Tracker.database.enums.RoleTypeEnum;
import com.Delivery.Tracker.database.model.UserEntity;
import com.Delivery.Tracker.database.repository.UserRepository;
import com.Delivery.Tracker.dto.request.LoginRequestDTO;
import com.Delivery.Tracker.dto.request.RegisterRequestDTO;
import com.Delivery.Tracker.dto.response.TokenResponseDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceIntegrationTest {

    private static final String PASSWORD = "senha-segura";

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void registersDelivererWithoutCustomerAccount() throws Exception {
        TokenResponseDTO response = authService.registerDeliverer(
                new RegisterRequestDTO("Entregador", "ENTREGADOR@example.com", PASSWORD));

        UserEntity user = findUser("entregador@example.com");

        assertThat(response.token()).isNotBlank();
        assertThat(user.getRoles())
                .extracting(role -> role.getName())
                .containsExactly(RoleTypeEnum.ROLE_ENTREGADOR);
    }

    @Test
    void addsDelivererProfileToExistingCustomerAccount() throws Exception {
        authService.register(new RegisterRequestDTO("Cliente", "cliente@example.com", PASSWORD));

        TokenResponseDTO response = authService.registerDelivererForExistingCustomer(
                new LoginRequestDTO("cliente@example.com", PASSWORD));

        assertThat(response.token()).isNotBlank();
        assertThat(findUser("cliente@example.com").getRoles())
                .extracting(role -> role.getName())
                .containsExactlyInAnyOrder(RoleTypeEnum.ROLE_CLIENTE, RoleTypeEnum.ROLE_ENTREGADOR);
    }

    @Test
    void addsCustomerProfileToExistingDelivererAccount() throws Exception {
        authService.registerDeliverer(
                new RegisterRequestDTO("Entregador", "entregador@example.com", PASSWORD));

        TokenResponseDTO response = authService.registerCustomerForExistingDeliverer(
                new LoginRequestDTO("entregador@example.com", PASSWORD));

        assertThat(response.token()).isNotBlank();
        assertThat(findUser("entregador@example.com").getRoles())
                .extracting(role -> role.getName())
                .containsExactlyInAnyOrder(RoleTypeEnum.ROLE_ENTREGADOR, RoleTypeEnum.ROLE_CLIENTE);
    }

    private UserEntity findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email).orElseThrow();
    }
}
