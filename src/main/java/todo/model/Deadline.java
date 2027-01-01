package todo.model;

import java.time.LocalDate;

public record Deadline(LocalDate date) {

    public static Deadline of(LocalDate date, LocalDate today) {
        if (date.isBefore(today)) {
            throw new BusinessRuleException("Deadline must be today or later.");
        }
        return new Deadline(date);
    }

    public boolean isBefore(LocalDate day) {
        return date.isBefore(day);
    }
}
