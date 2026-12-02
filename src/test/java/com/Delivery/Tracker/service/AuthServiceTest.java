package com.Delivery.Tracker.service;

import com.Delivery.Tracker.config.TokenProvider;
import com.Delivery.Tracker.database.enums.RoleTypeEnum;
import com.Delivery.Tracker.database.model.RoleEntity;
import com.Delivery.Tracker.database.model.UserEntity;
import com.Delivery.Tracker.database.repository.RoleRepository;
import com.Delivery.Tracker.database.repository.UserRepository;
import com.Delivery.Tracker.dto.request.LoginRequestDTO;
import com.Delivery.Tracker.dto.request.RegisterRequestDTO;
import com.Delivery.Tracker.dto.response.TokenResponseDTO;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String EMAIL = "user@example.com";
    private static final String PASSWORD = "test-password";
    private static final long EXPIRATION = 3_600_000;

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private TokenProvider tokenProvider;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private Authentication authentication;
    @InjectMocks private AuthService authService;

    @BeforeEach
    void configureExpiration() {
        ReflectionTestUtils.setField(authService, "expirationTime", EXPIRATION);
    }

    @ParameterizedTest
    @EnumSource(RoleTypeEnum.class)
    void registersNewAccountWithEncodedPasswordAndRequestedRole(RoleTypeEnum roleType) throws Exception {
        RoleEntity role = RoleEntity.builder().name(roleType).build();
        when(roleRepository.findByName(roleType)).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(PASSWORD)).thenReturn("encoded-password");
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(tokenProvider.generateToken(authentication)).thenReturn("jwt");
        RegisterRequestDTO request = new RegisterRequestDTO("User", " User@Example.com ", PASSWORD);

        TokenResponseDTO result = roleType == RoleTypeEnum.ROLE_CLIENTE
                ? authService.register(request)
                : authService.registerDeliverer(request);

        ArgumentCaptor<UserEntity> savedUser = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).existsByEmailIgnoreCase(EMAIL);
        verify(userRepository).save(savedUser.capture());
        assertThat(savedUser.getValue().getEmail()).isEqualTo(EMAIL);
        assertThat(savedUser.getValue().getPassword()).isEqualTo("encoded-password");
        assertThat(savedUser.getValue().getRoles()).containsExactly(role);
        assertThat(result).isEqualTo(new TokenResponseDTO("jwt", EXPIRATION));
    }

    @Test
    void rejectsDuplicateEmailBeforeSaving() {
        when(userRepository.existsByEmailIgnoreCase(EMAIL)).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequestDTO("User", EMAIL, PASSWORD)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("An account with this email already exists.");
        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder, authenticationManager, tokenProvider);
    }

    @Test
    void authenticatesWithNormalizedEmailAndReturnsToken() throws Exception {
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(tokenProvider.generateToken(authentication)).thenReturn("jwt");

        TokenResponseDTO result = authService.login(new LoginRequestDTO(" User@Example.com ", PASSWORD));

        ArgumentCaptor<Authentication> credentials = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(credentials.capture());
        assertThat(credentials.getValue()).isInstanceOf(UsernamePasswordAuthenticationToken.class);
        assertThat(credentials.getValue().getName()).isEqualTo(EMAIL);
        assertThat(credentials.getValue().getCredentials()).isEqualTo(PASSWORD);
        assertThat(result).isEqualTo(new TokenResponseDTO("jwt", EXPIRATION));
    }

    @Test
    void rejectsInvalidCredentialsWithoutIssuingToken() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Rejected"));

        assertThatThrownBy(() -> authService.login(new LoginRequestDTO(EMAIL, PASSWORD)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Invalid credentials.");
        verifyNoInteractions(tokenProvider);
    }
}
