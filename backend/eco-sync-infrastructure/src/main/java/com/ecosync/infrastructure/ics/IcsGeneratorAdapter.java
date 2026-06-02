package com.ecosync.infrastructure.ics;

import com.ecosync.application.exception.EcoSyncException;
import com.ecosync.application.exception.ErrorCode;
import com.ecosync.application.port.out.IcsGeneratorPort;
import com.ecosync.domain.event.EconomicIndicator;
import com.ecosync.domain.event.MarketHoliday;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Date;
import net.fortuna.ical4j.model.DateTime;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.*;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class IcsGeneratorAdapter implements IcsGeneratorPort {

    private static final DateTimeFormatter BASIC_DATE = DateTimeFormatter.BASIC_ISO_DATE;
    private static final DateTimeFormatter BASIC_DATETIME = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

    @Override
    public byte[] generate(List<MarketHoliday> holidays, List<EconomicIndicator> indicators) {
        Calendar calendar = new Calendar();
        calendar.getProperties().add(new ProdId("-//EcoSync//EcoSync Calendar 1.0//EN"));
        calendar.getProperties().add(Version.VERSION_2_0);
        calendar.getProperties().add(CalScale.GREGORIAN);

        for (MarketHoliday holiday : holidays) {
            try {
                Date date = new Date(holiday.getEventDate().format(BASIC_DATE));
                String summary = "[%s] %s (HOLIDAY)".formatted(holiday.getCountryCode(), holiday.getTitle());
                String description = "국가: %s\n제목: %s\n거래소: %s\n유형: HOLIDAY".formatted(
                        holiday.getCountryCode(), holiday.getTitle(), holiday.getExchange());
                VEvent vEvent = new VEvent(date, summary);
                vEvent.getProperties().add(new Uid(holiday.getUid()));
                vEvent.getProperties().add(new Description(description));
                calendar.getComponents().add(vEvent);
            } catch (Exception e) {
                throw new EcoSyncException(ErrorCode.CALENDAR_GENERATION_FAILED);
            }
        }

        for (EconomicIndicator indicator : indicators) {
            try {
                VEvent vEvent;
                if (indicator.getEventTime() != null) {
                    String dateTime = indicator.getEventDate().atTime(indicator.getEventTime())
                            .format(BASIC_DATETIME);
                    vEvent = new VEvent(new DateTime(dateTime), indicator.getTitle());
                } else {
                    vEvent = new VEvent(new Date(indicator.getEventDate().format(BASIC_DATE)), indicator.getTitle());
                }
                vEvent.getProperties().add(new Uid(indicator.getUid()));
                vEvent.getProperties().add(new Description(buildIndicatorDescription(indicator)));
                calendar.getComponents().add(vEvent);
            } catch (Exception e) {
                throw new EcoSyncException(ErrorCode.CALENDAR_GENERATION_FAILED);
            }
        }

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            new CalendarOutputter().output(calendar, out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new EcoSyncException(ErrorCode.CALENDAR_GENERATION_FAILED);
        }
    }

    private String buildIndicatorDescription(EconomicIndicator indicator) {
        return "국가: %s\n카테고리: %s\n중요도: %s\nForecast: %s\nPrevious: %s\nActual: %s".formatted(
                indicator.getCountryCode(),
                indicator.getIndicatorCategory().getDisplayName(),
                indicator.getImpact(),
                orDash(indicator.getForecast()),
                orDash(indicator.getPrevious()),
                orDash(indicator.getActual()));
    }

    private String orDash(String value) {
        return value != null ? value : "-";
    }
}
