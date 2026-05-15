package com.eaglebank.repository;

import com.eaglebank.domain.Account;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class AccountRepository {

    private final ConcurrentMap<String, Account> accountsByNumber = new ConcurrentHashMap<>();

    public Account save(Account account) {
        accountsByNumber.put(account.getAccountNumber(), account);
        return account;
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        return Optional.ofNullable(accountsByNumber.get(accountNumber));
    }

    public List<Account> findByOwnerUserId(String userId) {
        return accountsByNumber.values().stream()
                .filter(a -> a.getOwnerUserId().equals(userId))
                .sorted(Comparator.comparing(Account::getCreatedTimestamp))
                .toList();
    }

    public boolean existsByOwnerUserId(String userId) {
        return accountsByNumber.values().stream()
                .anyMatch(a -> a.getOwnerUserId().equals(userId));
    }

    public void deleteByAccountNumber(String accountNumber) {
        accountsByNumber.remove(accountNumber);
    }
}
