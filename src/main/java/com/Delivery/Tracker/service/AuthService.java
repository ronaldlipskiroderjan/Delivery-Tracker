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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.expiration}")
    private long expirationTime;

    @Transactional(rollbackOn = Exception.class)
    public TokenResponseDTO register(RegisterRequestDTO dto) throws Exception {
        return registerNewUser(dto, RoleTypeEnum.ROLE_CLIENTE);
    }

    @Transactional(rollbackOn = Exception.class)
    public TokenResponseDTO registerDeliverer(RegisterRequestDTO dto) throws Exception {
        return registerNewUser(dto, RoleTypeEnum.ROLE_ENTREGADOR);
    }

    @Transactional(rollbackOn = Exception.class)
    public TokenResponseDTO registerDelivererForExistingCustomer(LoginRequestDTO dto) throws Exception {
        return addRoleToExistingUser(dto, RoleTypeEnum.ROLE_CLIENTE, RoleTypeEnum.ROLE_ENTREGADOR);
    }

    @Transactional(rollbackOn = Exception.class)
    public TokenResponseDTO registerCustomerForExistingDeliverer(LoginRequestDTO dto) throws Exception {
        return addRoleToExistingUser(dto, RoleTypeEnum.ROLE_ENTREGADOR, RoleTypeEnum.ROLE_CLIENTE);
    }

    public TokenResponseDTO login(LoginRequestDTO dto) throws Exception {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizeEmail(dto.email()), dto.password()));
            String token = tokenProvider.generateToken(authentication);
            return new TokenResponseDTO(token, expirationTime);
        } catch (BadCredentialsException ex) {
            throw new BadRequestException("Invalid credentials.");
        }
    }

    public TokenResponseDTO refreshToken(Authentication authentication) {
        return new TokenResponseDTO(
                tokenProvider.generateToken(authentication),
                expirationTime);
    }

    private TokenResponseDTO registerNewUser(RegisterRequestDTO dto, RoleTypeEnum roleType) throws Exception {
        String email = normalizeEmail(dto.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("An account with this email already exists.");
        }

        RoleEntity role = getRole(roleType);
        HashSet<RoleEntity> roles = new HashSet<>();
        roles.add(role);

        userRepository.save(UserEntity.builder()
                .name(dto.name())
                .email(email)
                .password(passwordEncoder.encode(dto.password()))
                .roles(roles)
                .build());

        return login(new LoginRequestDTO(email, dto.password()));
    }

    private TokenResponseDTO addRoleToExistingUser(
            LoginRequestDTO dto,
            RoleTypeEnum requiredRole,
            RoleTypeEnum newRole
    ) throws Exception {
        String email = normalizeEmail(dto.email());

        // Verify the password before changing the account roles.
        login(new LoginRequestDTO(email, dto.password()));

        UserEntity user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadRequestException("User not found."));

        if (!hasRole(user, requiredRole)) {
            throw new BadRequestException("The account does not have the " + roleLabel(requiredRole) + " role.");
        }
        if (hasRole(user, newRole)) {
            throw new BadRequestException("The account already has the " + roleLabel(newRole) + " role.");
        }

        user.getRoles().add(getRole(newRole));
        userRepository.save(user);

        return login(new LoginRequestDTO(email, dto.password()));
    }

    private RoleEntity getRole(RoleTypeEnum roleType) throws BadRequestException {
        return roleRepository.findByName(roleType)
                .orElseThrow(() -> new BadRequestException("The " + roleLabel(roleType) + " role is not configured."));
    }

    private boolean hasRole(UserEntity user, RoleTypeEnum roleType) {
        return user.getRoles().stream()
                .anyMatch(role -> roleType == role.getName());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String roleLabel(RoleTypeEnum roleType) {
        return roleType == RoleTypeEnum.ROLE_CLIENTE ? "customer" : "deliverer";
    }
}
