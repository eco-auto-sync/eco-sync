package com.ecosync.infrastructure.persistence.repository;

import com.ecosync.infrastructure.persistence.entity.SubscriptionIndicatorCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubscriptionIndicatorCategoryJpaRepository extends JpaRepository<SubscriptionIndicatorCategoryEntity, Long> {
    List<SubscriptionIndicatorCategoryEntity> findBySubscription_Id(Long subscriptionId);

    @Modifying
    @Query("DELETE FROM SubscriptionIndicatorCategoryEntity c WHERE c.subscription.id = :subscriptionId")
    void deleteBySubscriptionId(@Param("subscriptionId") Long subscriptionId);
}
