package br.com.zenon;

import java.io.FileInputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TransactionIngestor {
    public List<Transaction> read(String fileName) {
        ArrayList<Transaction> transactions = new ArrayList<>();
        Path path = Path.of(fileName);
        try {
            List<String> lines = Files.readAllLines(path);
            return lines.stream()
                .skip(1)
                .limit(1000)
                .map(this::getTransaction)
                .toList();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public List<Transaction> readOld(String fileName) {
        ArrayList<Transaction> transactions = new ArrayList<>();

        try(FileInputStream fis = new FileInputStream(fileName);
        Scanner scanner = new Scanner(fis)) {
            int lineCount = 0;

            while (scanner.hasNext()) {
                String line = scanner.nextLine();
                lineCount++;

                if(lineCount == 1) {
                    continue;
                }

                if(lineCount > 1001){
                    break;
                }

                Transaction transaction = getTransaction(line);

                transactions.add(transaction);
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo " + fileName, e);
        }

        return transactions;
    }

    private Transaction getTransaction(String line) {
        String[] chunks = line.split(",");
        int step = Integer.parseInt(chunks[0]);
        TransactionType transactionType = TransactionType.valueOf(chunks[1]);
        BigDecimal amount = new BigDecimal(chunks[2]);
        var origin = new TransactionCustomer(chunks[3],new BigDecimal(chunks[4]), new BigDecimal(chunks[5]));
        var recipient = new TransactionCustomer(chunks[6], new BigDecimal(chunks[7]),new BigDecimal(chunks[8]));
        boolean isFraud = "1".equals(chunks[9]);
        boolean isFlaggedFraud = "1".equals(chunks[10]);

        Transaction transaction = new Transaction(step,transactionType, amount, origin,
                recipient,isFraud, isFlaggedFraud);
        return transaction;
    }
}
