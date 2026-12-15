package com.digitalbanking.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerDTO(
        Long id,
        @NotBlank @Size(min = 4, max = 100) String name,
        @NotBlank @Email String email) {
}
