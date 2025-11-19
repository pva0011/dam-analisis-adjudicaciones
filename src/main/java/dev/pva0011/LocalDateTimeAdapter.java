package dev.pva0011;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LocalDateTimeAdapter extends XmlAdapter<String, LocalDateTime> {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public LocalDateTime unmarshal(String v) {
        return (v == null || v.isEmpty()) ? null : LocalDateTime.parse(v, FMT);
    }

    @Override
    public String marshal(LocalDateTime v) {
        return (v == null) ? null : v.format(FMT);
    }
}
