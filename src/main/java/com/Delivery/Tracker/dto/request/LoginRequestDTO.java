package com.Delivery.Tracker.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "must not be blank") String email,
        @NotBlank(message = "must not be blank") String password
) {
}
