package ru.yandex.practicum.sleeptracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class SleepLogLoader {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");
    private static final String SEPARATOR = ";";
    private static final int FIELDS_COUNT = 3;

    public List<SleepingSession> load(String fileName) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(fileName));
        return IntStream.range(0, lines.size())
                .filter(index -> !lines.get(index).isBlank())
                .mapToObj(index -> parseSession(lines.get(index), index + 1))
                .collect(Collectors.toList());
    }

    private SleepingSession parseSession(String line, int lineNumber) {
        String[] parts = line.split(SEPARATOR);
        if (parts.length != FIELDS_COUNT) {
            throw new SleepLogFormatException("Ошибка в строке " + lineNumber
                    + ": ожидалось полей — " + FIELDS_COUNT + ", найдено — " + parts.length);
        }

        return new SleepingSession(
                parseDateTime(parts[0].trim(), lineNumber),
                parseDateTime(parts[1].trim(), lineNumber),
                parseQuality(parts[2].trim(), lineNumber)
        );
    }

    private LocalDateTime parseDateTime(String text, int lineNumber) {
        try {
            return LocalDateTime.parse(text, FORMATTER);
        } catch (DateTimeParseException e) {
            throw new SleepLogFormatException("Ошибка в строке " + lineNumber
                    + ": неверная дата или время \"" + text + "\"");
        }
    }

    private SleepQuality parseQuality(String text, int lineNumber) {
        try {
            return SleepQuality.valueOf(text);
        } catch (IllegalArgumentException e) {
            throw new SleepLogFormatException("Ошибка в строке " + lineNumber
                    + ": неизвестное качество сна \"" + text + "\"");
        }
    }
}
