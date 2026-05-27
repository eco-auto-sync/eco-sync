package com.ecosync.infrastructure.persistence.mapper;

import com.ecosync.domain.event.MarketHoliday;
import com.ecosync.infrastructure.persistence.entity.MarketHolidayEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MarketHolidayMapper {
    MarketHoliday toDomain(MarketHolidayEntity entity);
    MarketHolidayEntity toEntity(MarketHoliday domain);

    default MarketHolidayEntity toUpdatedEntity(MarketHolidayEntity existing, MarketHoliday domain) {
        return MarketHolidayEntity.builder()
                .id(existing.getId())
                .uid(domain.getUid())
                .title(domain.getTitle())
                .eventDate(domain.getEventDate())
                .eventTime(domain.getEventTime())
                .countryCode(domain.getCountryCode())
                .exchange(domain.getExchange())
                .isClosed(domain.getIsClosed())
                .build();
    }
}
