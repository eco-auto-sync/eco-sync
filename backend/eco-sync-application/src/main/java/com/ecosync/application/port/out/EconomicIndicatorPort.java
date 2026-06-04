package com.ecosync.application.port.out;

import com.ecosync.domain.event.EconomicIndicator;
import com.ecosync.domain.event.IndicatorCategory;
import com.ecosync.domain.event.Importance;

import java.util.List;
import java.util.Set;

public interface EconomicIndicatorPort {
    List<EconomicIndicator> findByCountryCodesAndCategoryAndImpacts(
            Set<String> countryCodes, IndicatorCategory category, Set<Importance> impacts);

    void upsertAll(List<EconomicIndicator> indicators);
}
