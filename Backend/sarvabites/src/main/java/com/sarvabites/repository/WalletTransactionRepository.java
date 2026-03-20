package com.sarvabites.repository;

import com.sarvabites.entity.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Long> {
    List<WalletTransaction> findByUserIdOrderByTransactionDateDesc(Long userId);
    List<WalletTransaction> findByUserIdAndType(Long userId, String type);
    List<WalletTransaction> findByReferenceType(String referenceType);
}