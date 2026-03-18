package com.ordermanagement.payment.service.repository;

import com.ordermanagement.payment.service.config.SqlQueryProvider;
import com.ordermanagement.payment.service.dto.Payment;
import com.ordermanagement.payment.service.dto.PaymentStatus;
import com.ordermanagement.payment.service.exceptions.PaymentException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class PaymentRepository {
    private final JdbcTemplate jdbcTemplate;
    private final SqlQueryProvider sqlQueryProvider;

    private Payment mapPaymentRow(ResultSet rs, int rowNum) throws SQLException {

        Payment payment = new Payment();

        payment.setPaymentId(rs.getLong("payment_id"));
        payment.setOrderId(rs.getLong("order_id"));
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setCurrency(rs.getString("currency"));
        payment.setMethod(rs.getString("method"));//convert one row ->obj


        payment.setStatus(
                PaymentStatus.valueOf(rs.getString("status"))
        );

        payment.setIdempotencyKey(rs.getString("idempotency_key"));


        payment.setCreatedAt(
                rs.getTimestamp("created_at").toInstant()
        );

        payment.setUpdatedAt(
                rs.getTimestamp("updated_at").toInstant()
        );

        return payment;
    }
    public Payment findById(Long id) {
        String findByIdSql = sqlQueryProvider.getQuery("payment.findById");
        List<Payment> list =
                jdbcTemplate.query(findByIdSql, this::mapPaymentRow, id);

        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);//returns firts elemet bez id is unique
    }
    public Payment findByIdempotencyKey(String key) {
        String findByIdempotencyKeySql =
                sqlQueryProvider.getQuery("payment.findByIdempotencyKey");

        List<Payment> list =
                jdbcTemplate.query(findByIdempotencyKeySql, this::mapPaymentRow, key);//collects list res

        if (list.isEmpty()) {
            return null;
        }

        return list.get(0);
    }
    public Long save(Payment payment) {
        String insertSql = sqlQueryProvider.getQuery("payment.insert");
         try{
             return jdbcTemplate.queryForObject(
                insertSql,
                Long.class,
                payment.getOrderId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getMethod(),
                payment.getStatus().name(),
                payment.getIdempotencyKey(),
                java.sql.Timestamp.from(payment.getCreatedAt()),
                java.sql.Timestamp.from(payment.getUpdatedAt()));
         }
         catch (DuplicateKeyException ex) {
             throw new PaymentException(
                     "Payment with same idempotency key already exists",
                     HttpStatus.CONFLICT,
                     "DUPLICATE_PAYMENT"
             );

    }
    }
    public void updateStatus(Long id, PaymentStatus status) {
        String updateStatusSql =
                sqlQueryProvider.getQuery("payment.updateStatus");
        jdbcTemplate.update(updateStatusSql, status.name(), id);
    }

    public Payment findByOrderId(Long orderId) {
        String findByOrderIdSql =
                sqlQueryProvider.getQuery("payment.findByOrderId");
        List<Payment> list =
                jdbcTemplate.query(findByOrderIdSql, this::mapPaymentRow, orderId);

        return list.isEmpty() ? null : list.get(0);
    }
}






