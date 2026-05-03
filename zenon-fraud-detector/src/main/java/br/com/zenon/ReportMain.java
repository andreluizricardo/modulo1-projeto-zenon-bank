package br.com.zenon;
import  br.com.zenon.TransactionReport.Statistics;
public class ReportMain {
    void main() {

        String filePath = "data/PS_20174392719_1491204439457_log.csv";
        var transactionReport = new TransactionReport();
        Statistics statistics = transactionReport.generateReport(filePath);

        IO.println("""
                Total de linhas: %d 
                Total de fraudes: %d
                Valor total transacionado: %.2f
                """.formatted(statistics.totalTransactions(), statistics.totalFrauds(), statistics.totalAmount()));


    }
}
