package com.sarvabites.repository;

import com.sarvabites.entity.ClaimRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ClaimRequestRepository extends JpaRepository<ClaimRequest, Long> {
    List<ClaimRequest> findByUserIdOrderByRequestDateDesc(Long userId);
    List<ClaimRequest> findByStatus(String status);
    List<ClaimRequest> findByUserIdAndStatus(Long userId, String status);
    boolean existsByUserIdAndRequestDateBetween(Long userId, LocalDateTime start, LocalDateTime end);
    long countByStatus(String status);
    List<ClaimRequest> findByProcessedBy(Long adminId);
}