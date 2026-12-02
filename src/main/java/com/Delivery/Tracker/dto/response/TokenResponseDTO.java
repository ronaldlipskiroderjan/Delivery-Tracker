package com.Delivery.Tracker.dto.response;

public record TokenResponseDTO(
        String token,
        long expirationTime
) {
}
