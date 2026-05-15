package com.eaglebank.service;

import com.eaglebank.domain.Account;
import com.eaglebank.domain.AccountType;
import com.eaglebank.dto.account.AccountResponse;
import com.eaglebank.dto.account.CreateAccountRequest;
import com.eaglebank.dto.account.ListAccountsResponse;
import com.eaglebank.dto.account.UpdateAccountRequest;
import com.eaglebank.exception.ForbiddenException;
import com.eaglebank.exception.ResourceNotFoundException;
import com.eaglebank.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final IdGenerator idGenerator;

    public AccountService(AccountRepository accountRepository, IdGenerator idGenerator) {
        this.accountRepository = accountRepository;
        this.idGenerator = idGenerator;
    }

    public AccountResponse createAccount(CreateAccountRequest request, String authenticatedUserId) {
        OffsetDateTime now = OffsetDateTime.now();
        Account account = Account.builder()
                .accountNumber(idGenerator.newAccountNumber())
                .ownerUserId(authenticatedUserId)
                .name(request.name())
                .accountType(AccountType.fromValue(request.accountType()))
                .balance(BigDecimal.ZERO.setScale(2))
                .createdTimestamp(now)
                .updatedTimestamp(now)
                .build();

        accountRepository.save(account);
        return toResponse(account);
    }

    public ListAccountsResponse listAccountsForUser(String authenticatedUserId) {
        List<AccountResponse> accounts = accountRepository.findByOwnerUserId(authenticatedUserId).stream()
                .map(AccountService::toResponse)
                .toList();
        return new ListAccountsResponse(accounts);
    }

    public AccountResponse fetchAccount(String accountNumber, String authenticatedUserId) {
        Account account = requireAccount(accountNumber);
        requireOwner(account, authenticatedUserId);
        return toResponse(account);
    }

    public AccountResponse updateAccount(String accountNumber, UpdateAccountRequest request, String authenticatedUserId) {
        Account account = requireAccount(accountNumber);
        requireOwner(account, authenticatedUserId);

        if (request.name() != null) {
            account.setName(request.name());
        }
        if (request.accountType() != null) {
            account.setAccountType(AccountType.fromValue(request.accountType()));
        }
        account.setUpdatedTimestamp(OffsetDateTime.now());
        accountRepository.save(account);
        return toResponse(account);
    }

    public void deleteAccount(String accountNumber, String authenticatedUserId) {
        Account account = requireAccount(accountNumber);
        requireOwner(account, authenticatedUserId);
        accountRepository.deleteByAccountNumber(accountNumber);
    }

    Account requireAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found: " + accountNumber));
    }

    void requireOwner(Account account, String authenticatedUserId) {
        if (!account.getOwnerUserId().equals(authenticatedUserId)) {
            throw new ForbiddenException("You are not allowed to access this bank account");
        }
    }

    static AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getAccountNumber(),
                Account.SORT_CODE,
                account.getName(),
                account.getAccountType().getValue(),
                account.getBalance(),
                Account.CURRENCY,
                account.getCreatedTimestamp(),
                account.getUpdatedTimestamp()
        );
    }
}
