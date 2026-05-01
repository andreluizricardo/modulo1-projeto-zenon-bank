import br.com.zenon.*;

import static br.com.zenon.TransactionType.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static br.com.zenon.TransactionType.*;

public class Main {
    static void main(String[] args) {
        String filePath = "data/PS_20174392719_1491204439457_log.csv";
        String filePathE = "data/paysim_with_bad_data.csv";
        boolean isFraud = true;
        var t1 = new Transaction(1, PAYMENT, new BigDecimal("9839.64"),
                new TransactionCustomer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36")),
                new TransactionCustomer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0")),
                false, false);

        var t2 = new Transaction (743,CASH_OUT, new BigDecimal("850002.52"),
                new TransactionCustomer("C1280323807",new BigDecimal("850002.52"), new BigDecimal("0.0")),
                new TransactionCustomer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63")),
                true, false);

        IO.println(t1);
        IO.println(t2);
        IO.println("---------------------------------------------------------------");
        var transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = transactionIngestor.read(filePath);
        List<Transaction> transactionsErr = transactionIngestor.read(filePathE);

        transactions.stream().limit(10).forEach(IO::println);
        //IO.println("----------------------------------ERROR------------------------");
        transactionsErr.forEach(IO::println);
        var fraudAnalyzer = new FraudAnalyzer(transactions);
        var transactionListRepository = new TransactionListRepository(transactions);
        var transactionMapRepository = new TransactionMapRepository(transactions);
        List<BigDecimal> highestFraudsAmounts = fraudAnalyzer.findHeghestValueFrauds(3, isFraud);
        List<String> originSusp = fraudAnalyzer.findTopSuspiciousClients(5, isFraud);
        Map<TransactionType, Long> findCountByType = fraudAnalyzer.countFraudsByType(isFraud);
        String notFoundOriginName = "C12345";
        String existingOriginName = "C351297720";

        IO.println("1. Total de Fraudes: " + fraudAnalyzer.countFrauds(isFraud));
        IO.println("2. Top 3 Fraudes de Maior Valor: ");
        highestFraudsAmounts.stream().forEach(amount -> IO.println(" - %.2f ".formatted(amount)));
        IO.println("3. Clientes Suspeitos: ");
        originSusp.stream().forEach(IO::println);
        IO.println("4. Prejuízo Total: " + fraudAnalyzer.calculateTotalFraudLoss(isFraud));
        IO.println("5. Fraudes por Tipo: ");
        findCountByType.forEach((TransactionType type, Long count) -> IO.println("- %s: %d".formatted(type, count)));

        transactionListRepository
                .findByOrginName(notFoundOriginName)
                .ifPresentOrElse(IO::println, () -> IO.println("Tranação não encontrada para " + notFoundOriginName) );

        long startTimeList = System.nanoTime();
        transactionListRepository
                .findByOrginName(existingOriginName)
                .ifPresentOrElse(IO::println, () -> IO.println("Tranação não encontrada para " + existingOriginName) );
        long endTimeList = System.nanoTime();

        IO.println("Tempo de busca " + (endTimeList - startTimeList) /1_000_000.0  + "ms");

        long startTimeMap = System.nanoTime();
        transactionMapRepository
                .findByOrginName(existingOriginName)
                .ifPresentOrElse(IO::println, () -> IO.println("Tranação não encontrada para " + existingOriginName) );
        long endTimeMap = System.nanoTime();

        IO.println("Tempo de busca " + (endTimeMap - startTimeMap) /1_000_000.0  + "ms");

    }
}

//


