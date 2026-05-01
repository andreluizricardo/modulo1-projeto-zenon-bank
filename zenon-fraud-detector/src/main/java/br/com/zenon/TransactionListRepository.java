package br.com.zenon;

import java.util.*;

public class TransactionListRepository implements TransactionRepository {
    private final List<Transaction> transactions;
    public TransactionListRepository(List<Transaction> transactions) {
        Objects.requireNonNull(transactions);
        this.transactions = transactions;
    }

    @Override
    public Optional<Transaction> findByOrginName(String originName) {
        return transactions
                .stream()
                .filter(t -> t.origin().name().equals(originName))
                .findFirst();
    }
}
