package com.eaglebank.service;

import com.eaglebank.domain.Account;
import com.eaglebank.domain.AccountType;
import com.eaglebank.dto.account.AccountResponse;
import com.eaglebank.dto.account.CreateAccountRequest;
import com.eaglebank.exception.ForbiddenException;
import com.eaglebank.exception.ResourceNotFoundException;
import com.eaglebank.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock private AccountRepository accountRepository;
    @Mock private IdGenerator idGenerator;

    @InjectMocks private AccountService accountService;

    @Test
    void createAccountInitialisesBalanceToZero() {
        when(idGenerator.newAccountNumber()).thenReturn("01000001");

        AccountResponse response = accountService.createAccount(
                new CreateAccountRequest("My Account", "personal"), "usr-1");

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        org.mockito.Mockito.verify(accountRepository).save(captor.capture());
        Account saved = captor.getValue();

        assertThat(saved.getAccountNumber()).isEqualTo("01000001");
        assertThat(saved.getOwnerUserId()).isEqualTo("usr-1");
        assertThat(saved.getBalance()).isEqualByComparingTo("0.00");
        assertThat(response.sortCode()).isEqualTo("10-10-10");
        assertThat(response.currency()).isEqualTo("GBP");
    }

    @Test
    void fetchAccountThrowsForbiddenWhenNotOwner() {
        when(accountRepository.findByAccountNumber("01000001"))
                .thenReturn(Optional.of(buildAccount("01000001", "usr-1")));

        assertThatThrownBy(() -> accountService.fetchAccount("01000001", "usr-2"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void fetchAccountThrowsNotFoundWhenMissing() {
        when(accountRepository.findByAccountNumber("01999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.fetchAccount("01999999", "usr-1"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private Account buildAccount(String number, String ownerId) {
        OffsetDateTime now = OffsetDateTime.now();
        return Account.builder()
                .accountNumber(number)
                .ownerUserId(ownerId)
                .name("My Account")
                .accountType(AccountType.PERSONAL)
                .balance(new BigDecimal("0.00"))
                .createdTimestamp(now)
                .updatedTimestamp(now)
                .build();
    }
}
