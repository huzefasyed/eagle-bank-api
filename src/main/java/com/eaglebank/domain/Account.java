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
public class Account {

    public static final String SORT_CODE = "10-10-10";
    public static final String CURRENCY = "GBP";

    private String accountNumber;
    private String ownerUserId;
    private String name;
    private AccountType accountType;
    private BigDecimal balance;
    private OffsetDateTime createdTimestamp;
    private OffsetDateTime updatedTimestamp;
}
