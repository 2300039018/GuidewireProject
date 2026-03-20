package com.sarvabites.repository;

import com.sarvabites.entity.RegisteredApp;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RegisteredAppRepository extends JpaRepository<RegisteredApp, Long> {
    List<RegisteredApp> findByUserId(Long userId);
    Optional<RegisteredApp> findByUserIdAndAppName(Long userId, String appName);
    Optional<RegisteredApp> findByUserIdAndAppNameAndStatus(Long userId, String appName, String status);
    List<RegisteredApp> findByStatus(String status);
    long countByStatus(String status);
}