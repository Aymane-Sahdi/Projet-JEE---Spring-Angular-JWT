package com.digitalbanking.dtos;

import com.digitalbanking.enums.AccountStatus;
import java.time.LocalDateTime;

/**
 * One shape for both account kinds: overDraft is set for current accounts,
 * interestRate for saving accounts.
 */
public record BankAccountDTO(
        String id,
        String type,
        double balance,
        LocalDateTime createdAt,
        AccountStatus status,
        CustomerDTO customer,
        Double overDraft,
        Double interestRate) {
}
