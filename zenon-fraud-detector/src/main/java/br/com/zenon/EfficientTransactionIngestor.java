package br.com.zenon;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class EfficientTransactionIngestor {

    public static final int LINE_BATCH_SIZE = 2500;
    private final Semaphore dbPermits = new Semaphore(10);

    public void readAsBatch(String fileName, Consumer<List<Transaction>> batchConsumer) {
        ArrayList<Transaction> transactions = new ArrayList<>();
        Path path = Path.of(fileName);
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
             Stream<String> lines = Files.lines(path).skip(1)) {

            var iterator = lines.iterator();

            List<String> lineBatch= new ArrayList<>(LINE_BATCH_SIZE);

            while(iterator.hasNext()) {
              String line = iterator.next();
              lineBatch.add(line);

              if(lineBatch.size() >= LINE_BATCH_SIZE) {
                IO.println("Executando batch.......");
                  List<String> currentLineBatch = List.copyOf(lineBatch);
                  executor.submit(() -> {
                      try {
                          executeBatch(currentLineBatch, batchConsumer);
                      } catch (Exception e) {
                          e.printStackTrace();
                      }
                  });
                lineBatch.clear();
              }
            }

            if(lineBatch.isEmpty()) {
                IO.println("Executando batch final.......");
                List<String> currentLineBatch = List.copyOf(lineBatch);
                executor.submit(() -> {
                    try {
                        executeBatch(currentLineBatch, batchConsumer);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void readAsStream(String fileName, Consumer<Transaction> consumer) {
        ArrayList<Transaction> transactions = new ArrayList<>();
        Path path = Path.of(fileName);
        try(Stream<String> lines = Files.lines(path)) {

             lines
                .skip(1)
                .map(this::getTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .forEach(consumer);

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

    private void executeBatch(List<String> lineBatch, Consumer<List<Transaction>> batchConsumer) {
        List<Transaction> transactionBatch = lineBatch
                .stream()
                .map(this::getTransaction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        try {
            dbPermits.acquire();
            try {
                batchConsumer.accept(transactionBatch);
            } finally {
                dbPermits.release();
            }
        } catch (Exception e) {
            Thread.currentThread().interrupt();
        }
    }

}
