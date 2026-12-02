package com.Delivery.Tracker.service;

import com.Delivery.Tracker.database.model.UserEntity;
import com.Delivery.Tracker.database.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return findUser(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));
    }

    private Optional<UserEntity> findUser(String identifier) {
        try {
            return userRepository.findById(UUID.fromString(identifier));
        } catch (IllegalArgumentException ex) {
            return userRepository.findByEmailIgnoreCase(identifier);
        }
    }
}
