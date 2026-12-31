package ru.yandex.practicum.sleeptracker;

import java.time.LocalDateTime;

public class TestSessions {

    // даты в формате ISO: 2025-10-01T22:15
    public static SleepingSession session(String start, String end, SleepQuality quality) {
        return new SleepingSession(LocalDateTime.parse(start), LocalDateTime.parse(end), quality);
    }

    public static SleepingSession session(String start, String end) {
        return session(start, end, SleepQuality.GOOD);
    }
}
