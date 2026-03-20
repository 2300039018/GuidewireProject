package com.sarvabites.repository;

import com.sarvabites.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    Optional<User> findByPhone(String phone);
    
    List<User> findByRole(String role);
    List<User> findByActiveTrue();
    List<User> findByVerifiedTrue();
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") String role);
    
    // THIS IS THE FIX: Added the method required by AdminService Line 51
    @Query("SELECT u.subscriptionType, COUNT(u) FROM User u GROUP BY u.subscriptionType")
    List<Object[]> countBySubscriptionType();
    
    @Query("SELECT u FROM User u WHERE u.subscriptionEndDate IS NOT NULL AND u.subscriptionEndDate < CURRENT_TIMESTAMP")
    List<User> findUsersWithExpiredSubscriptions();
    
    @Query("SELECT u FROM User u WHERE u.subscriptionPlan IS NOT NULL AND u.subscriptionEndDate > CURRENT_TIMESTAMP")
    List<User> findUsersWithActiveSubscriptions();
    
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.walletBalance = u.walletBalance + :amount WHERE u.id = :userId")
    void addToWallet(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
    
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.walletBalance = u.walletBalance - :amount WHERE u.id = :userId AND u.walletBalance >= :amount")
    int deductFromWallet(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
    
    @Query("SELECT SUM(u.walletBalance) FROM User u")
    BigDecimal getTotalWalletBalance();
    
    @Query("SELECT AVG(u.walletBalance) FROM User u")
    BigDecimal getAverageWalletBalance();
    
    @Query("SELECT u FROM User u WHERE u.registeredDate BETWEEN :startDate AND :endDate")
    List<User> findUsersRegisteredBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(u) FROM User u WHERE FUNCTION('DATE', u.registeredDate) = CURRENT_DATE")
    long countNewUsersToday();
    
    @Query("SELECT u FROM User u WHERE u.lastClaimDate IS NOT NULL ORDER BY u.lastClaimDate DESC")
    List<User> findUsersWithRecentClaims();
}
