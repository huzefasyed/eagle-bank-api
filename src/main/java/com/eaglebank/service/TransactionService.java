package com.eaglebank.service;

import com.eaglebank.domain.Account;
import com.eaglebank.domain.Transaction;
import com.eaglebank.domain.TransactionType;
import com.eaglebank.dto.transaction.CreateTransactionRequest;
import com.eaglebank.dto.transaction.ListTransactionsResponse;
import com.eaglebank.dto.transaction.TransactionResponse;
import com.eaglebank.exception.InsufficientFundsException;
import com.eaglebank.exception.ResourceNotFoundException;
import com.eaglebank.repository.AccountRepository;
import com.eaglebank.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final IdGenerator idGenerator;

    public TransactionService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              AccountService accountService,
                              IdGenerator idGenerator) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
        this.idGenerator = idGenerator;
    }

    public TransactionResponse createTransaction(String accountNumber,
                                                 CreateTransactionRequest request,
                                                 String authenticatedUserId) {

        Account account = accountService.requireAccount(accountNumber);
        accountService.requireOwner(account, authenticatedUserId);

        TransactionType type = TransactionType.fromValue(request.type());
        BigDecimal amount = request.amount().setScale(2);

        BigDecimal newBalance = applyToBalance(account.getBalance(), amount, type);
        account.setBalance(newBalance);
        account.setUpdatedTimestamp(OffsetDateTime.now());
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .id(idGenerator.newTransactionId())
                .accountNumber(account.getAccountNumber())
                .userId(authenticatedUserId)
                .type(type)
                .amount(amount)
                .reference(request.reference())
                .createdTimestamp(OffsetDateTime.now())
                .build();
        transactionRepository.save(transaction);
        return toResponse(transaction);
    }

    public ListTransactionsResponse listTransactions(String accountNumber, String authenticatedUserId) {

        Account account = accountService.requireAccount(accountNumber);
        accountService.requireOwner(account, authenticatedUserId);

        List<TransactionResponse> transactions = transactionRepository.findByAccountNumber(accountNumber).stream()
                .map(TransactionService::toResponse)
                .toList();
        return new ListTransactionsResponse(transactions);
    }

    public TransactionResponse fetchTransaction(String accountNumber, String transactionId, String authenticatedUserId) {

        Account account = accountService.requireAccount(accountNumber);
        accountService.requireOwner(account, authenticatedUserId);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + transactionId));

        if (!transaction.getAccountNumber().equals(accountNumber)) {
            throw new ResourceNotFoundException("Transaction not found on account: " + transactionId);
        }
        return toResponse(transaction);
    }

    private static BigDecimal applyToBalance(BigDecimal currentBalance, BigDecimal amount, TransactionType type) {

        return switch (type) {

            case DEPOSIT -> currentBalance.add(amount);

            case WITHDRAWAL -> {
                BigDecimal updated = currentBalance.subtract(amount);
                if (updated.signum() < 0) {
                    throw new InsufficientFundsException("Insufficient funds for withdrawal");
                }
                yield updated;
            }
        };
    }

    static TransactionResponse toResponse(Transaction t) {

        return new TransactionResponse(
                t.getId(),
                t.getAmount(),
                Transaction.CURRENCY,
                t.getType().getValue(),
                t.getReference(),
                t.getUserId(),
                t.getCreatedTimestamp()
        );
    }
}
