package com.Delivery.Tracker.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequestDTO(
        @NotBlank(message = "must not be blank") String name,
        @NotBlank(message = "must not be blank") String email,
        @NotBlank(message = "must not be blank") String password
) {
}
