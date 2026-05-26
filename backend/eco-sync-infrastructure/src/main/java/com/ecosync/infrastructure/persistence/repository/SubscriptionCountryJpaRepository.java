package com.ecosync.infrastructure.persistence.repository;

import com.ecosync.infrastructure.persistence.entity.SubscriptionCountryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubscriptionCountryJpaRepository extends JpaRepository<SubscriptionCountryEntity, Long> {
    List<SubscriptionCountryEntity> findBySubscription_Id(Long subscriptionId);

    @Modifying
    @Query("DELETE FROM SubscriptionCountryEntity c WHERE c.subscription.id = :subscriptionId")
    void deleteBySubscriptionId(@Param("subscriptionId") Long subscriptionId);
}
