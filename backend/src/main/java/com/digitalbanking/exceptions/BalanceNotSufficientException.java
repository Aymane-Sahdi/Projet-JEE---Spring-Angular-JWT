package com.digitalbanking.exceptions;

public class BalanceNotSufficientException extends RuntimeException {
    public BalanceNotSufficientException(String accountId) {
        super("Balance not sufficient on account " + accountId);
    }
}
