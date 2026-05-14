package br.com.zenon;

import java.util.List;

public class IngestionMain {
    void main() {
        String filePath = "data/PS_20174392719_1491204439457_log.csv";
        var transactionIngestor = new EfficientTransactionIngestor();
        var repository = new TransactionSQLRepository();

        long startTimeSQL = System.nanoTime();
        IO.println("Iniciando adição das tranações no DB ----->");
        transactionIngestor.readAsBatch(filePath, repository::saveAll);

        long endTimeSQL = System.nanoTime();
        IO.println("finalizando adição das tranações no DB <-----");
        IO.println("Tempo ingestão no DB " + (endTimeSQL - startTimeSQL) /1_000_000.0  + "ms");
    }
}
