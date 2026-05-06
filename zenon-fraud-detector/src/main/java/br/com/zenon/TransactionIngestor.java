package br.com.zenon;

import java.io.FileInputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static java.lang.System.*;

public class TransactionIngestor {
    public static final int FRAUD_LIMIT = 10_000;
    public List<Transaction> read(String fileName) {
        ArrayList<Transaction> transactions = new ArrayList<>();
        Path path = Path.of(fileName);
        try {
            List<String> lines = Files.readAllLines(path);
            return lines.stream()
                .skip(1)
                .limit(FRAUD_LIMIT)
                .map(this::getTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Optional<Transaction> getTransaction(String line) {
        try {
            String[] chunks = line.split(",");

            int step = Integer.parseInt(chunks[0]);
            TransactionType transactionType = TransactionType.valueOf(chunks[1]);
            if(chunks[2] == null || chunks[2].trim().isEmpty()) throw new IllegalArgumentException("O valor de amount não pode ser nulo nem vazio");
            BigDecimal amount = new BigDecimal(chunks[2]);
            var origin = new TransactionCustomer(chunks[3],new BigDecimal(chunks[4]), new BigDecimal(chunks[5]));
            var recipient = new TransactionCustomer(chunks[6], new BigDecimal(chunks[7]),new BigDecimal(chunks[8]));
            boolean isFraud = "1".equals(chunks[9]);
            boolean isFlaggedFraud = "1".equals(chunks[10]);

            return Optional.of(new Transaction(step,transactionType, amount, origin,
                    recipient,isFraud, isFlaggedFraud));
        } catch (Exception e) {
            System.err.println("Erro ao converter linha: " + line + " | " + e.getMessage());
        }
        return Optional.empty();
    }
}
