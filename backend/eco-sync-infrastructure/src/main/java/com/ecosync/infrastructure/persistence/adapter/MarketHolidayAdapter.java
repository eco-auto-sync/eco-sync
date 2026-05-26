package com.ecosync.infrastructure.persistence.adapter;

import com.ecosync.application.port.out.MarketHolidayPort;
import com.ecosync.domain.event.MarketHoliday;
import com.ecosync.infrastructure.persistence.entity.MarketHolidayEntity;
import com.ecosync.infrastructure.persistence.mapper.MarketHolidayMapper;
import com.ecosync.infrastructure.persistence.repository.MarketHolidayJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MarketHolidayAdapter implements MarketHolidayPort {

    private final MarketHolidayJpaRepository repository;
    private final MarketHolidayMapper mapper;

    @Override
    public List<MarketHoliday> findByExchanges(List<String> exchanges) {
        return repository.findByExchangeIn(exchanges)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void upsertAll(List<MarketHoliday> holidays) {
        for (MarketHoliday holiday : holidays) {
            MarketHolidayEntity entity = repository.findByUid(holiday.getUid())
                    .map(existing -> buildUpdated(existing, holiday))
                    .orElseGet(() -> mapper.toEntity(holiday));
            repository.save(entity);
        }
    }

    private MarketHolidayEntity buildUpdated(MarketHolidayEntity existing, MarketHoliday holiday) {
        return MarketHolidayEntity.builder()
                .id(existing.getId())
                .uid(holiday.getUid())
                .title(holiday.getTitle())
                .eventDate(holiday.getEventDate())
                .eventTime(holiday.getEventTime())
                .countryCode(holiday.getCountryCode())
                .exchange(holiday.getExchange())
                .isClosed(holiday.getIsClosed())
                .build();
    }
}
