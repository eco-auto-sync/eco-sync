package com.ecosync.infrastructure.persistence.mapper;

import com.ecosync.domain.event.MarketHoliday;
import com.ecosync.infrastructure.persistence.entity.MarketHolidayEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MarketHolidayMapper {
    MarketHoliday toDomain(MarketHolidayEntity entity);
    MarketHolidayEntity toEntity(MarketHoliday domain);
}
