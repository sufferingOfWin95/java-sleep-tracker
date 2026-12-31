package ru.yandex.practicum.sleeptracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SleepLogLoader {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");
    private static final String SEPARATOR = ";";

    public List<SleepingSession> load(String fileName) throws IOException {
        try (Stream<String> lines = Files.lines(Path.of(fileName))) {
            return lines
                    .filter(line -> !line.isBlank())
                    .map(this::parseSession)
                    .collect(Collectors.toList());
        }
    }

    private SleepingSession parseSession(String line) {
        String[] parts = line.split(SEPARATOR);
        return new SleepingSession(
                LocalDateTime.parse(parts[0].trim(), FORMATTER),
                LocalDateTime.parse(parts[1].trim(), FORMATTER),
                SleepQuality.valueOf(parts[2].trim())
        );
    }
}
