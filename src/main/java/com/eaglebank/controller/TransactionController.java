package com.eaglebank.controller;

import com.eaglebank.dto.transaction.CreateTransactionRequest;
import com.eaglebank.dto.transaction.ListTransactionsResponse;
import com.eaglebank.dto.transaction.TransactionResponse;
import com.eaglebank.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/accounts/{accountNumber}/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@PathVariable String accountNumber,
                                                 @Valid @RequestBody CreateTransactionRequest request) {
        return transactionService.createTransaction(accountNumber, request, AuthenticatedUser.currentUserId());
    }

    @GetMapping
    public ListTransactionsResponse listTransactions(@PathVariable String accountNumber) {
        return transactionService.listTransactions(accountNumber, AuthenticatedUser.currentUserId());
    }

    @GetMapping("/{transactionId}")
    public TransactionResponse fetchTransaction(@PathVariable String accountNumber,
                                                @PathVariable String transactionId) {
        return transactionService.fetchTransaction(accountNumber, transactionId, AuthenticatedUser.currentUserId());
    }
}
