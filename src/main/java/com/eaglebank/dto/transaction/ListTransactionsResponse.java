package com.eaglebank.dto.transaction;

import java.util.List;

public record ListTransactionsResponse(List<TransactionResponse> transactions) {
}
