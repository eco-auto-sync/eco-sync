package com.ecosync.infrastructure.persistence.entity;

import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Comment;

@Entity
@Table(name = "subscription_indicator_categories")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SubscriptionIndicatorCategoryEntity extends BaseUpdatedEntity {

    @Comment("구독 경제지표 카테고리 PK")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Comment("구독 FK")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private SubscriptionEntity subscription;

    @Comment("카테고리 (MONETARY_POLICY | INFLATION | EMPLOYMENT | GROWTH | LEADING | HOUSING)")
    @Enumerated(EnumType.STRING)
    @Column(name = "indicator_category", nullable = false, length = 30)
    private IndicatorCategory indicatorCategory;

    @Comment("중요도 필터 (HIGH | MEDIUM | LOW)")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Importance impact;
}
