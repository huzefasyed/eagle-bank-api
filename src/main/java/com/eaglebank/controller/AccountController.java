package com.eaglebank.controller;

import com.eaglebank.dto.account.AccountResponse;
import com.eaglebank.dto.account.CreateAccountRequest;
import com.eaglebank.dto.account.ListAccountsResponse;
import com.eaglebank.dto.account.UpdateAccountRequest;
import com.eaglebank.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest request) {
        return accountService.createAccount(request, AuthenticatedUser.currentUserId());
    }

    @GetMapping
    public ListAccountsResponse listAccounts() {
        return accountService.listAccountsForUser(AuthenticatedUser.currentUserId());
    }

    @GetMapping("/{accountNumber}")
    public AccountResponse fetchAccount(@PathVariable String accountNumber) {
        return accountService.fetchAccount(accountNumber, AuthenticatedUser.currentUserId());
    }

    @PatchMapping("/{accountNumber}")
    public AccountResponse updateAccount(@PathVariable String accountNumber,
                                         @Valid @RequestBody UpdateAccountRequest request) {
        return accountService.updateAccount(accountNumber, request, AuthenticatedUser.currentUserId());
    }

    @DeleteMapping("/{accountNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(@PathVariable String accountNumber) {
        accountService.deleteAccount(accountNumber, AuthenticatedUser.currentUserId());
    }
}
