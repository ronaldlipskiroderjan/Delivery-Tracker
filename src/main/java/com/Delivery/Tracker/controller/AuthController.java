package com.Delivery.Tracker.controller;

import com.Delivery.Tracker.dto.request.LoginRequestDTO;
import com.Delivery.Tracker.dto.request.RegisterRequestDTO;
import com.Delivery.Tracker.dto.response.TokenResponseDTO;
import com.Delivery.Tracker.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/customer")
    public ResponseEntity<TokenResponseDTO> registerCustomer(
            @Valid @RequestBody RegisterRequestDTO dto
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(dto));
    }

    @PostMapping("/register/deliverer")
    public ResponseEntity<TokenResponseDTO> registerDeliverer(
            @Valid @RequestBody RegisterRequestDTO dto
    ) throws Exception {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerDeliverer(dto));
    }

    @PostMapping("/register/deliverer/existing-customer")
    public TokenResponseDTO registerDelivererForExistingCustomer(
            @Valid @RequestBody LoginRequestDTO dto, Authentication authentication
    ) throws Exception {
        requireOwnAccount(dto, authentication);
        return authService.registerDelivererForExistingCustomer(dto);
    }

    @PostMapping("/register/customer/existing-deliverer")
    public TokenResponseDTO registerCustomerForExistingDeliverer(
            @Valid @RequestBody LoginRequestDTO dto, Authentication authentication
    ) throws Exception {
        requireOwnAccount(dto, authentication);
        return authService.registerCustomerForExistingDeliverer(dto);
    }

    @PostMapping("/login")
    public TokenResponseDTO login(@Valid @RequestBody LoginRequestDTO dto) throws Exception {
        return authService.login(dto);
    }

    @PostMapping("/refresh")
    public TokenResponseDTO refreshToken(Authentication authentication) {
        return authService.refreshToken(authentication);
    }

    private void requireOwnAccount(LoginRequestDTO dto, Authentication authentication) {
        if (!authentication.getName().equalsIgnoreCase(dto.email().trim())) {
            throw new AccessDeniedException("Access denied.");
        }
    }
}
