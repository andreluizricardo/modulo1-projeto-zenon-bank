package br.com.zenon;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TransactionMapRepository implements TransactionRepository{
    private final Map<String, Transaction> transactionsByOriginName;
    public TransactionMapRepository(List<Transaction> transactions) {
        Objects.requireNonNull(transactions);
        this.transactionsByOriginName = transactions
                    .stream()
                    .collect(
                            Collectors.toMap(transaction -> transaction.origin().name(),
                                    Function.identity())
                    );
    }

    @Override
    public void save(Transaction transaction) {
        this.transactionsByOriginName.putIfAbsent(transaction.origin().name(), transaction);
    }

    @Override
    public Optional<Transaction> findByOrginName(String originName) {
        return Optional.ofNullable(transactionsByOriginName.get(originName));
    }
}
