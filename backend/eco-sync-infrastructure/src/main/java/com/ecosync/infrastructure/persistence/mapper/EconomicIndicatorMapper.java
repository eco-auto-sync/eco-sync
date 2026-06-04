package com.ecosync.infrastructure.persistence.mapper;

import com.ecosync.domain.event.EconomicIndicator;
import com.ecosync.infrastructure.persistence.entity.EconomicIndicatorEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EconomicIndicatorMapper {
    EconomicIndicator toDomain(EconomicIndicatorEntity entity);
    EconomicIndicatorEntity toEntity(EconomicIndicator domain);

    default EconomicIndicatorEntity toUpdatedEntity(EconomicIndicatorEntity existing, EconomicIndicator domain) {
        return EconomicIndicatorEntity.builder()
                .id(existing.getId())
                .uid(domain.getUid())
                .title(domain.getTitle())
                .eventDate(domain.getEventDate())
                .eventTime(domain.getEventTime())
                .countryCode(domain.getCountryCode())
                .indicatorCategory(domain.getIndicatorCategory())
                .impact(domain.getImpact())
                .actual(domain.getActual() != null ? domain.getActual() : existing.getActual())
                .forecast(domain.getForecast())
                .previous(domain.getPrevious())
                .unit(domain.getUnit())
                .build();
    }
}
