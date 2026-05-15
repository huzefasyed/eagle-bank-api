package com.eaglebank.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    public static final String CURRENCY = "GBP";

    private String id;
    private String accountNumber;
    private String userId;
    private TransactionType type;
    private BigDecimal amount;
    private String reference;
    private OffsetDateTime createdTimestamp;
}
