package com.eaglebank.dto.account;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record AccountResponse(
        String accountNumber,
        String sortCode,
        String name,
        String accountType,
        BigDecimal balance,
        String currency,
        OffsetDateTime createdTimestamp,
        OffsetDateTime updatedTimestamp
) {
}
