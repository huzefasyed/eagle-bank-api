package com.eaglebank.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class IdGenerator {

    private static final String ALPHANUMERIC = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int USER_SUFFIX_LENGTH = 10;
    private static final int TXN_SUFFIX_LENGTH = 12;

    private final SecureRandom random = new SecureRandom();
    private long accountSequence = 1_000_000L;

    public String newUserId() {
        return "usr-" + randomSuffix(USER_SUFFIX_LENGTH);
    }

    public String newTransactionId() {
        return "tan-" + randomSuffix(TXN_SUFFIX_LENGTH);
    }

    public String newAccountNumber() {
        accountSequence++;
        return String.format("01%06d", accountSequence % 1_000_000L);
    }

    private String randomSuffix(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUMERIC.charAt(random.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }
}
