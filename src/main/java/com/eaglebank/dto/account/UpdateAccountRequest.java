package com.eaglebank.dto.account;

public record UpdateAccountRequest(
        String name,
        String accountType
) {
}
