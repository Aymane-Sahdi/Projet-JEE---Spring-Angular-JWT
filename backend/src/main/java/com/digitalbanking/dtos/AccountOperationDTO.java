package com.digitalbanking.dtos;

import com.digitalbanking.enums.OperationType;
import java.time.LocalDateTime;

public record AccountOperationDTO(
        Long id,
        LocalDateTime operationDate,
        double amount,
        OperationType type,
        String description) {
}
