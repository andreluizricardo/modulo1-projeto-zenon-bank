package br.com.zenon;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

import static br.com.zenon.TransactionType.PAYMENT;

public class DBMain {
    void main() {
        ConnectionFactory.getConnection();
        IO.println("Conexão com o DB criada");
        String filePath = "data/PS_20174392719_1491204439457_log.csv";
        String originName = "C1231006815";
        String wrongOriginName = "C10000015";
        var transactionIngestor = new TransactionIngestor();
        var repository = new TransactionSQLRepository();

        long startTimeSQL = System.nanoTime();
        List<Transaction> transactions = transactionIngestor.read(filePath);
        IO.println(transactions.size());

        IO.println("Iniciando adição das tranações no DB ----->");
        transactions.forEach(repository::save);
        //repository.saveAll(transactions);
        long endTimeSQL = System.nanoTime();
        IO.println("finalizando adição das tranações no DB <-----");
        IO.println("Tempo iserção " + (endTimeSQL - startTimeSQL) /1_000_000.0  + "ms");

        repository.findByOrginName(originName)
               .ifPresentOrElse(IO::println, () -> IO.println("Tranação não encontrada para " + originName) );
    }
}
