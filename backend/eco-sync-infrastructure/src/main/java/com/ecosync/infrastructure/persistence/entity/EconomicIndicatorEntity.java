package com.ecosync.infrastructure.persistence.entity;

import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "economic_indicators")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EconomicIndicatorEntity extends BaseUpdatedEntity {

    @Comment("경제지표 PK")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Comment("iCal UID — 배치 upsert 기준 키")
    @Column(nullable = false, unique = true)
    private String uid;

    @Comment("지표명")
    @Column(nullable = false, length = 200)
    private String title;

    @Comment("발표 날짜 (UTC)")
    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Comment("발표 시각 (NULL = 시각 미정)")
    @Column(name = "event_time")
    private LocalTime eventTime;

    @Comment("국가 코드")
    @Column(name = "country_code", nullable = false, length = 10)
    private String countryCode;

    @Comment("카테고리 (MONETARY_POLICY | INFLATION | EMPLOYMENT | GROWTH | LEADING | HOUSING)")
    @Enumerated(EnumType.STRING)
    @Column(name = "indicator_category", nullable = false, length = 30)
    private IndicatorCategory indicatorCategory;

    @Comment("중요도 (HIGH | MEDIUM | LOW)")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Importance impact;

    @Comment("실제 발표값 (발표 전 NULL)")
    @Column(length = 50)
    private String actual;

    @Comment("예측값")
    @Column(length = 50)
    private String forecast;

    @Comment("직전값")
    @Column(length = 50)
    private String previous;

    @Comment("단위 (%, B USD, K 등)")
    @Column(length = 20)
    private String unit;
}
