package com.eaglebank.dto.account;

import jakarta.validation.constraints.NotBlank;

public record CreateAccountRequest(
        @NotBlank(message = "name is required") String name,
        @NotBlank(message = "accountType is required") String accountType
) {
}
