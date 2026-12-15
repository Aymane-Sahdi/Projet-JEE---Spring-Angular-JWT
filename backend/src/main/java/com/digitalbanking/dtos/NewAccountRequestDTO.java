package com.digitalbanking.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Body of POST /accounts/current (uses overDraft) and POST /accounts/saving (uses interestRate).
 */
public record NewAccountRequestDTO(
        @NotNull Long customerId,
        @PositiveOrZero double initialBalance,
        @PositiveOrZero double overDraft,
        @PositiveOrZero double interestRate) {
}
