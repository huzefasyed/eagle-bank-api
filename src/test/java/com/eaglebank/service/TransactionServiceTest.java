package com.eaglebank.service;

import com.eaglebank.domain.Account;
import com.eaglebank.domain.AccountType;
import com.eaglebank.domain.Transaction;
import com.eaglebank.domain.TransactionType;
import com.eaglebank.dto.transaction.CreateTransactionRequest;
import com.eaglebank.dto.transaction.TransactionResponse;
import com.eaglebank.exception.ForbiddenException;
import com.eaglebank.exception.InsufficientFundsException;
import com.eaglebank.exception.ResourceNotFoundException;
import com.eaglebank.repository.AccountRepository;
import com.eaglebank.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private AccountRepository accountRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private IdGenerator idGenerator;

    private AccountService accountService;
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(accountRepository, idGenerator);
        transactionService = new TransactionService(accountRepository, transactionRepository, accountService, idGenerator);
    }

    @Test
    void depositIncreasesBalanceAndPersistsTransaction() {
        Account account = buildAccount("01000001", "usr-1", "100.00");
        when(accountRepository.findByAccountNumber("01000001")).thenReturn(Optional.of(account));
        when(idGenerator.newTransactionId()).thenReturn("tan-abc");

        TransactionResponse response = transactionService.createTransaction(
                "01000001",
                new CreateTransactionRequest(new BigDecimal("50.00"), "GBP", "deposit", "salary"),
                "usr-1");

        assertThat(account.getBalance()).isEqualByComparingTo("150.00");
        assertThat(response.id()).isEqualTo("tan-abc");
        assertThat(response.type()).isEqualTo("deposit");
        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void withdrawalDecreasesBalanceWhenFundsSufficient() {
        Account account = buildAccount("01000001", "usr-1", "100.00");
        when(accountRepository.findByAccountNumber("01000001")).thenReturn(Optional.of(account));
        when(idGenerator.newTransactionId()).thenReturn("tan-abc");

        transactionService.createTransaction(
                "01000001",
                new CreateTransactionRequest(new BigDecimal("40.00"), "GBP", "withdrawal", null),
                "usr-1");

        assertThat(account.getBalance()).isEqualByComparingTo("60.00");
    }

    @Test
    void withdrawalThrowsWhenInsufficientFundsAndDoesNotMutateBalance() {
        Account account = buildAccount("01000001", "usr-1", "10.00");
        when(accountRepository.findByAccountNumber("01000001")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> transactionService.createTransaction(
                "01000001",
                new CreateTransactionRequest(new BigDecimal("50.00"), "GBP", "withdrawal", null),
                "usr-1"))
                .isInstanceOf(InsufficientFundsException.class);

        assertThat(account.getBalance()).isEqualByComparingTo("10.00");
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void createTransactionThrowsForbiddenWhenAccountBelongsToAnotherUser() {
        Account account = buildAccount("01000001", "usr-1", "100.00");
        when(accountRepository.findByAccountNumber("01000001")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> transactionService.createTransaction(
                "01000001",
                new CreateTransactionRequest(new BigDecimal("50.00"), "GBP", "deposit", null),
                "usr-2"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void createTransactionThrowsNotFoundWhenAccountMissing() {
        when(accountRepository.findByAccountNumber("01999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.createTransaction(
                "01999999",
                new CreateTransactionRequest(new BigDecimal("50.00"), "GBP", "deposit", null),
                "usr-1"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void fetchTransactionReturnsNotFoundWhenTransactionDoesNotBelongToAccount() {
        Account account = buildAccount("01000001", "usr-1", "100.00");
        when(accountRepository.findByAccountNumber("01000001")).thenReturn(Optional.of(account));

        Transaction t = Transaction.builder()
                .id("tan-other")
                .accountNumber("01000002")
                .userId("usr-1")
                .type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("10.00"))
                .createdTimestamp(OffsetDateTime.now())
                .build();
        when(transactionRepository.findById("tan-other")).thenReturn(Optional.of(t));

        assertThatThrownBy(() -> transactionService.fetchTransaction("01000001", "tan-other", "usr-1"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private Account buildAccount(String number, String ownerId, String balance) {
        OffsetDateTime now = OffsetDateTime.now();
        return Account.builder()
                .accountNumber(number)
                .ownerUserId(ownerId)
                .name("Main")
                .accountType(AccountType.PERSONAL)
                .balance(new BigDecimal(balance))
                .createdTimestamp(now)
                .updatedTimestamp(now)
                .build();
    }
}
