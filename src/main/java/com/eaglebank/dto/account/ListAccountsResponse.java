package com.eaglebank.dto.account;

import java.util.List;

public record ListAccountsResponse(List<AccountResponse> accounts) {
}
