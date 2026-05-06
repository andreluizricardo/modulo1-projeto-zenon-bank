package br.com.zenon;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository{

    @Override
    public void save(Transaction transaction) {
        String sql = """
                insert into transactions (step, `type`, amount, name_origin, old_balance_orgin, new_balance_origin,
                name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud)
                values(?,?,?,?,?,?,?,?,?,?,?);
            """;

        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, transaction.step());
            ps.setString(2, transaction.type().name());
            ps.setBigDecimal(3, transaction.amount());
            ps.setString(4, transaction.origin().name());
            ps.setBigDecimal(5, transaction.origin().oldBalance());
            ps.setBigDecimal(6, transaction.origin().newBalance());
            ps.setString(7, transaction.recipient().name());
            ps.setBigDecimal(8, transaction.recipient().oldBalance());
            ps.setBigDecimal(9, transaction.recipient().newBalance());
            ps.setBoolean(10, transaction.isFraud());
            ps.setBoolean(11, transaction.isFlaggedFraud());

            ps.execute();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar nova transação "+ e);
        }
    }

    @Override
    public Optional<Transaction> findByOrginName(String originName) {
        String sql = """
                select step, `type`, amount, name_origin, old_balance_orgin, new_balance_origin,
                name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud
                from transactions
                where name_origin = ?
                order by step
                LIMIT 1
            """;
        try (Connection conn = ConnectionFactory.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);) {

            ps.setString(1, originName);

            try(ResultSet rs = ps.executeQuery();) {
                if(rs.next()){
                    Transaction transaction = mapResultSetToTransaction(rs);
                    return Optional.of(transaction);
                } else {
                    IO.println("Transação não encontrada para a origin " + originName);
                    return Optional.empty();
                }
            } catch (Exception e) {
                throw new RuntimeException("Transação não encontrada para a origin: " + originName, e);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {

        int step = rs.getInt("step");
        TransactionType type = TransactionType.valueOf(rs.getString("type"));
        BigDecimal amount = rs.getBigDecimal("amount");
        String name_origin = rs.getString("name_origin");
        BigDecimal old_balance_orgin = rs.getBigDecimal("old_balance_orgin");
        BigDecimal new_balance_origin = rs.getBigDecimal("new_balance_origin");
        String name_recipient = rs.getString("name_recipient");
        BigDecimal old_balance_recipient = rs.getBigDecimal("old_balance_recipient");
        BigDecimal new_balance_recipient = rs.getBigDecimal("new_balance_recipient");
        boolean is_fraud = rs.getBoolean("is_fraud");
        boolean is_flagged_fraud = rs.getBoolean("is_flagged_fraud");
        TransactionCustomer origin = new TransactionCustomer(name_origin, old_balance_orgin,new_balance_origin);
        TransactionCustomer recipient = new TransactionCustomer(name_recipient, old_balance_recipient, new_balance_recipient);

        return new Transaction(step, type, amount, origin, recipient, is_fraud, is_flagged_fraud);
    }
}




;