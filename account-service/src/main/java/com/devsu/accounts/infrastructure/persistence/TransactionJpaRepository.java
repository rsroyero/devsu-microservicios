package com.devsu.accounts.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, Long> {

    List<TransactionEntity> findByAccountCustomerIdAndDateBetweenOrderByDateAsc(
            String customerId, LocalDateTime from, LocalDateTime to);
}
