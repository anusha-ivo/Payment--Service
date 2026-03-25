package com.ordermanagement.payment.service.repository;

import com.ordermanagement.payment.service.config.SqlQueryProvider;
import com.ordermanagement.payment.service.dto.PaymentStatus;
import com.ordermanagement.payment.service.entity.PaymentEntity;
import com.ordermanagement.payment.service.exceptions.PaymentException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PaymentRepository {
    private final JdbcTemplate jdbcTemplate;
    private final SqlQueryProvider sqlQueryProvider;

    private PaymentEntity mapPaymentRow(ResultSet rs, int rowNum) throws SQLException {

        PaymentEntity entity = new PaymentEntity();

        entity.setPaymentId(rs.getLong("payment_id"));
        entity.setOrderId(rs.getLong("order_id"));
        entity.setAmount(rs.getBigDecimal("amount"));
        entity.setCurrency(rs.getString("currency"));
        entity.setMethod(rs.getString("method"));
        entity.setStatus(rs.getString("status"));
        entity.setIdempotencyKey(rs.getString("idempotency_key"));
        entity.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        entity.setUpdatedAt(rs.getTimestamp("updated_at").toInstant());

        return entity;
    }
    public Optional<PaymentEntity> findById(Long id) {
        String findByIdSql = sqlQueryProvider.getQuery("payment.findById");
        List<PaymentEntity> list =
                jdbcTemplate.query(findByIdSql, this::mapPaymentRow, id);

        //returns firts elemet bez id is unique
        return list.stream().findFirst();
    }
    public Optional<PaymentEntity> findByIdempotencyKey(String key) {
        String findByIdempotencyKeySql =
                sqlQueryProvider.getQuery("payment.findByIdempotencyKey");

        List<PaymentEntity> list =
                jdbcTemplate.query(findByIdempotencyKeySql, this::mapPaymentRow, key);//collects list res

        return list.stream().findFirst();
    }
    public Long save(PaymentEntity payment) {

        String insertSql = sqlQueryProvider.getQuery("payment.insert");

        try {
            jdbcTemplate.queryForObject(
                    insertSql,
                    Long.class,
                    payment.getOrderId(),
                    payment.getAmount(),
                    payment.getCurrency(),
                    payment.getMethod(),
                    payment.getStatus(),
                    payment.getIdempotencyKey(),
                    Timestamp.from(payment.getCreatedAt()),
                    Timestamp.from(payment.getUpdatedAt())
            );

            return findByIdempotencyKey(payment.getIdempotencyKey())
                    .map(PaymentEntity::getPaymentId)
                    .orElseThrow(() -> new RuntimeException("Insert failed"));

        } catch (DuplicateKeyException ex) {
            throw new PaymentException(
                    "Payment with same idempotency key already exists",
                    HttpStatus.CONFLICT,
                    "DUPLICATE_PAYMENT"
            );
        }
    }
    public int updateStatus(Long id, PaymentStatus status) {
        String updateStatusSql =
                sqlQueryProvider.getQuery("payment.updateStatus");
         return jdbcTemplate.update(updateStatusSql, status.name(), id);
    }

    public Optional<PaymentEntity> findByOrderId(Long orderId) {
        String findByOrderIdSql =
                sqlQueryProvider.getQuery("payment.findByOrderId");
        List<PaymentEntity> list =
                jdbcTemplate.query(findByOrderIdSql, this::mapPaymentRow, orderId);
        return list.stream().findFirst();

    }
}






