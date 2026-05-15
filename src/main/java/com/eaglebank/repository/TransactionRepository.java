package com.eaglebank.repository;

import com.eaglebank.domain.Transaction;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class TransactionRepository {

    private final ConcurrentMap<String, Transaction> transactionsById = new ConcurrentHashMap<>();

    public Transaction save(Transaction transaction) {
        transactionsById.put(transaction.getId(), transaction);
        return transaction;
    }

    public Optional<Transaction> findById(String id) {
        return Optional.ofNullable(transactionsById.get(id));
    }

    public List<Transaction> findByAccountNumber(String accountNumber) {
        return transactionsById.values().stream()
                .filter(t -> t.getAccountNumber().equals(accountNumber))
                .sorted(Comparator.comparing(Transaction::getCreatedTimestamp))
                .toList();
    }
}
