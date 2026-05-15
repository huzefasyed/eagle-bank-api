package com.eaglebank.dto.transaction;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record CreateTransactionRequest(
        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.00", message = "amount must be at least 0.00")
        @DecimalMax(value = "10000.00", message = "amount must not exceed 10000.00")
        @Digits(integer = 5, fraction = 2, message = "amount must have up to two decimal places")
        BigDecimal amount,
        @NotBlank(message = "currency is required")
        @Pattern(regexp = "GBP", message = "currency must be 'GBP'")
        String currency,
        @NotBlank(message = "type is required")
        @Pattern(regexp = "deposit|withdrawal", message = "type must be 'deposit' or 'withdrawal'")
        String type,
        String reference
) {
}
