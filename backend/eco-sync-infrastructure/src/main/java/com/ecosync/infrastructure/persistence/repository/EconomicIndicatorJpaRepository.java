package com.ecosync.infrastructure.persistence.repository;

import com.ecosync.infrastructure.persistence.entity.EconomicIndicatorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EconomicIndicatorJpaRepository extends JpaRepository<EconomicIndicatorEntity, Long> {
    Optional<EconomicIndicatorEntity> findByUid(String uid);
}
