package com.ecosync.infrastructure.persistence.repository;

import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import com.ecosync.infrastructure.persistence.entity.EconomicIndicatorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface EconomicIndicatorJpaRepository extends JpaRepository<EconomicIndicatorEntity, Long> {
    Optional<EconomicIndicatorEntity> findByUid(String uid);

    List<EconomicIndicatorEntity> findByCountryCodeInAndIndicatorCategoryAndImpactIn(
            Set<String> countryCodes, IndicatorCategory indicatorCategory, Set<Importance> impacts);
}
