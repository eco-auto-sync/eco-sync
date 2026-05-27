package com.ecosync.infrastructure.persistence.repository;

import com.ecosync.infrastructure.persistence.entity.MarketHolidayEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MarketHolidayJpaRepository extends JpaRepository<MarketHolidayEntity, Long> {
    Optional<MarketHolidayEntity> findByUid(String uid);
    List<MarketHolidayEntity> findByExchangeIn(List<String> exchanges);
}
