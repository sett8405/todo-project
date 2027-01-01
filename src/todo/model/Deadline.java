package todo.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Value object: a Gregorian due date. */
public record Deadline(LocalDate date) {

    /** Creates a deadline from yyyy-MM-dd text. The date must be today or later. */
    public static Deadline parse(String text, LocalDate today) {
        LocalDate date;
        try {
            date = LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            throw new AppException("مهلت باید یک تاریخ معتبر میلادی به شکل yyyy-MM-dd باشد.");
        }
        if (date.isBefore(today)) {
            throw new AppException("مهلت نمی‌تواند قبل از امروز باشد.");
        }
        return new Deadline(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }
}
