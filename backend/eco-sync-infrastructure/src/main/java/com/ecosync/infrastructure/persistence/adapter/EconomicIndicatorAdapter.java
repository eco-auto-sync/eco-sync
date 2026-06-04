package com.ecosync.infrastructure.persistence.adapter;

import com.ecosync.application.port.out.EconomicIndicatorPort;
import com.ecosync.domain.event.EconomicIndicator;
import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import com.ecosync.infrastructure.persistence.mapper.EconomicIndicatorMapper;
import com.ecosync.infrastructure.persistence.entity.EconomicIndicatorEntity;
import com.ecosync.infrastructure.persistence.repository.EconomicIndicatorJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class EconomicIndicatorAdapter implements EconomicIndicatorPort {

    private final EconomicIndicatorJpaRepository repository;
    private final EconomicIndicatorMapper mapper;

    @Override
    public List<EconomicIndicator> findByCountryCodesAndCategoryAndImpacts(
            Set<String> countryCodes, IndicatorCategory category, Set<Importance> impacts) {
        return repository.findByCountryCodeInAndIndicatorCategoryAndImpactIn(countryCodes, category, impacts)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void upsertAll(List<EconomicIndicator> indicators) {
        for (EconomicIndicator indicator : indicators) {
            Optional<EconomicIndicatorEntity> existing = repository.findByUid(indicator.getUid());
            if (existing.isEmpty()) {
                repository.save(mapper.toEntity(indicator));
            } else {
                repository.save(mapper.toUpdatedEntity(existing.get(), indicator));
            }
        }
    }


}
