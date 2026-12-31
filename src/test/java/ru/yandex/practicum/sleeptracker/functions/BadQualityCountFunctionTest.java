package ru.yandex.practicum.sleeptracker.functions;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.SleepQuality;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.TestSessions.session;

class BadQualityCountFunctionTest {
    private final BadQualityCountFunction function = new BadQualityCountFunction();

    @Test
    void shouldCountOnlyBadSessions() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.BAD),
                session("2025-10-02T22:00", "2025-10-03T06:00", SleepQuality.NORMAL),
                session("2025-10-03T22:00", "2025-10-04T06:00", SleepQuality.BAD)
        );

        assertEquals(2L, function.apply(sessions).getValue());
    }

    @Test
    void shouldReturnZeroWhenNoBadSessions() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD)
        );

        assertEquals(0L, function.apply(sessions).getValue());
    }
}
