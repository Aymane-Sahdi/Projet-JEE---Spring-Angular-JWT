package com.digitalbanking.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/** Body of POST /accounts/debit and POST /accounts/credit. */
public record OperationRequestDTO(
        @NotBlank String accountId,
        @Positive double amount,
        String description) {
}
