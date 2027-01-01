package todo.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import todo.model.BusinessRuleException;
import todo.model.Priority;
import todo.model.TaskStatus;

public class Console {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private final BufferedReader in;
    private final PrintStream out;

    public Console(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void print(String line) {
        out.println(line);
    }

    public String ask(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new EndOfInputException();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public long askId(String prompt) {
        try {
            return Long.parseLong(ask(prompt).strip());
        } catch (NumberFormatException e) {
            throw new BusinessRuleException("ID must be a number.");
        }
    }

    public static Priority parsePriority(String text) {
        return switch (text.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new BusinessRuleException("Priority must be Low, Medium or High.");
        };
    }

    public static TaskStatus parseStatus(String text) {
        return switch (text.strip()) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.NOT_DONE;
            default -> throw new BusinessRuleException("Invalid status.");
        };
    }

    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new BusinessRuleException("Deadline must be a valid Gregorian date.");
        }
    }
}
