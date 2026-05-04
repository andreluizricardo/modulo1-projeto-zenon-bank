package br.com.zenon;
import  br.com.zenon.TransactionReport.Statistics;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {
    void main(String [] args) {
        String language = (args.length > 0 ? args[0]: "pt");
        String filePath = "data/PS_20174392719_1491204439457_log.csv";
        Locale localeUS = Locale.US;
        Locale localeBR = Locale.of("pt", "BR");
        var locale = Locale.of(language);

        var transactionReport = new TransactionReport();
        Statistics statistics = transactionReport.generateReport(filePath);

        ResourceBundle report = ResourceBundle.getBundle("report", locale);
        NumberFormat currencyFormatted = DecimalFormat.getCurrencyInstance(locale);
        currencyFormatted.setCurrency(Currency.getInstance("USD"));
        NumberFormat formaterNumber = NumberFormat.getIntegerInstance(locale);

        String totalTransactions = report.getString("label.total.transactions");
        String totalFrauds = report.getString("label.total.frauds");
        String totalAmount = report.getString("label.total.amount");

        String formattedAmount = currencyFormatted.format(statistics.totalAmount());
        String formattedTransactions = formaterNumber.format(statistics.totalTransactions());
        String formattedFraude = formaterNumber.format(statistics.totalFrauds());


        IO.println("""
                %s: %s
                %s: %s
                %s: %s
                """.formatted(totalTransactions, formattedTransactions,
                totalFrauds, formattedFraude,
                totalAmount, formattedAmount));


    }
}
