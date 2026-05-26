package com.ecosync.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "market_holidays")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class MarketHolidayEntity extends BaseUpdatedEntity {

    @Comment("휴장일 PK")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Comment("iCal UID — 배치 upsert 기준 키")
    @Column(nullable = false, unique = true)
    private String uid;

    @Comment("이벤트 제목")
    @Column(nullable = false)
    private String title;

    @Comment("이벤트 날짜 (UTC)")
    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Comment("이벤트 시각 (NULL = 종일 이벤트)")
    @Column(name = "event_time")
    private LocalTime eventTime;

    @Comment("국가 코드 (KR, US 등)")
    @Column(name = "country_code", nullable = false, length = 10)
    private String countryCode;

    @Comment("거래소 코드 (KRX, NYSE 등)")
    @Column(length = 20)
    private String exchange;

    @Comment("완전 휴장 여부")
    @Column(name = "is_closed")
    private Boolean isClosed;
}
