package ru.yandex.practicum.sleeptracker;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

public class SleepingSession {
    private static final LocalTime NIGHT_END = LocalTime.of(6, 0);

    private final LocalDateTime start;
    private final LocalDateTime end;
    private final SleepQuality quality;

    public SleepingSession(LocalDateTime start, LocalDateTime end, SleepQuality quality) {
        this.start = start;
        this.end = end;
        this.quality = quality;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public SleepQuality getQuality() {
        return quality;
    }

    public long getDurationMinutes() {
        return Duration.between(start, end).toMinutes();
    }

    // Ночь обозначается датой утра: ночь с 1 на 2 октября — это 2 октября.
    // Для дневного сна список будет пустым.
    public List<LocalDate> getNights() {
        return start.toLocalDate()
                .datesUntil(end.toLocalDate().plusDays(1))
                .filter(this::overlapsNight)
                .collect(Collectors.toList());
    }

    private boolean overlapsNight(LocalDate night) {
        return start.isBefore(night.atTime(NIGHT_END)) && end.isAfter(night.atStartOfDay());
    }
}
