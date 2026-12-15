package com.digitalbanking.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record TransferRequestDTO(
        @NotBlank String accountSource,
        @NotBlank String accountDestination,
        @Positive double amount,
        String description) {
}
