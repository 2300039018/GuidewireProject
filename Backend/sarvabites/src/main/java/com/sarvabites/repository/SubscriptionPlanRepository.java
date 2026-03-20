package com.sarvabites.repository;

import com.sarvabites.entity.SubscriptionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlan, Long> {
    List<SubscriptionPlan> findByActiveTrue();
    List<SubscriptionPlan> findByCategory(String category);
    List<SubscriptionPlan> findByOrderByPopularityDesc();
}