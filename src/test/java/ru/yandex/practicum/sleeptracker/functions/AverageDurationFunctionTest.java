package ru.yandex.practicum.sleeptracker.functions;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.TestSessions.session;

class AverageDurationFunctionTest {
    private final AverageDurationFunction function = new AverageDurationFunction();

    @Test
    void shouldCalculateAverageDuration() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00"),
                session("2025-10-02T14:00", "2025-10-02T14:50"),
                session("2025-10-02T23:00", "2025-10-03T08:00")
        );

        assertEquals(357L, function.apply(sessions).getValue());
    }

    @Test
    void shouldReturnZeroWhenNoSessions() {
        assertEquals(0L, function.apply(List.of()).getValue());
    }
}
