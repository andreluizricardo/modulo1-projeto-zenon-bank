package br.com.zenon;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FraudAnalyzer {
    private final List<Transaction> transactions;
    public FraudAnalyzer(List<Transaction> transactions) {
        Objects.requireNonNull(transactions);
        this.transactions = transactions;

    }

    public long countFrauds(boolean isFraud) {
        return fraudStream(isFraud)
                .count();
    }

    public List<BigDecimal> findHeghestValueFrauds(int limit, boolean isFraud) {
        return fraudStream(isFraud)
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .map(Transaction::amount)
                .limit(limit)
                .toList();

    }

    public List<String> findTopSuspiciousClients(int limit, boolean isFraud) {
        return fraudStream(isFraud)
                .sorted(Comparator.comparing(Transaction::amount).reversed())
                .map(transaction -> transaction.origin().name())
                .distinct()
                .limit(limit)
                .toList();
    }

    public BigDecimal calculateTotalFraudLoss(boolean isFraud) {
        return fraudStream(isFraud)
                .map(Transaction::amount )
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<TransactionType, Long> countFraudsByType(boolean isFraud) {
        return fraudStream(isFraud)
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
    }

    private Stream<Transaction> fraudStream(boolean isFraud) {
        return transactions
                .stream()
                .filter(t -> t.isFraud() == isFraud);
    }
}
