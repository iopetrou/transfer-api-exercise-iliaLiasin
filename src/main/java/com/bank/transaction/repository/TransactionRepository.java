package com.bank.transaction.repository;

import com.bank.transaction.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Transaction operations.
 * Standard CRUD operations available from JpaRepository.
 */
@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {
    Optional<TransactionEntity> findByIdempotencyKey(String id);
}
