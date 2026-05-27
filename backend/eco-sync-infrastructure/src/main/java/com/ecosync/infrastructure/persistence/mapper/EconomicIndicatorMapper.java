package com.ecosync.infrastructure.persistence.mapper;

import com.ecosync.domain.event.EconomicIndicator;
import com.ecosync.infrastructure.persistence.entity.EconomicIndicatorEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EconomicIndicatorMapper {
    EconomicIndicator toDomain(EconomicIndicatorEntity entity);
    EconomicIndicatorEntity toEntity(EconomicIndicator domain);
}
