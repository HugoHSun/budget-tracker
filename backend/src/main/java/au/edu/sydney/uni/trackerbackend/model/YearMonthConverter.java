package au.edu.sydney.uni.trackerbackend.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.YearMonth;

/**
 * Mapping Java YearMonth <-> VARCHAR "YYYY-MM".
 */
@Converter(autoApply = true)
public class YearMonthConverter implements AttributeConverter<YearMonth, String> {
    @Override public String convertToDatabaseColumn(YearMonth ym) {
        return ym == null ? null : ym.toString();
    }

    @Override public YearMonth convertToEntityAttribute(String db) {
        return db == null ? null : YearMonth.parse(db);
    }
}
