package ru.yandex.practicum.sleeptracker.functions;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.Chronotype;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.TestSessions.session;

class ChronotypeFunctionTest {
    private final ChronotypeFunction function = new ChronotypeFunction();

    @Test
    void shouldReturnOwl() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T10:00"),
                session("2025-10-03T01:00", "2025-10-03T11:00"),
                session("2025-10-03T21:00", "2025-10-04T06:00")
        );

        assertEquals(Chronotype.OWL, function.apply(sessions).getValue());
    }

    @Test
    void shouldReturnLark() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T21:00", "2025-10-02T06:00"),
                session("2025-10-02T21:30", "2025-10-03T06:30"),
                session("2025-10-03T23:30", "2025-10-04T10:00")
        );

        assertEquals(Chronotype.LARK, function.apply(sessions).getValue());
    }

    @Test
    void shouldReturnDove() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:30", "2025-10-02T08:00"),
                session("2025-10-02T23:30", "2025-10-03T07:30")
        );

        assertEquals(Chronotype.DOVE, function.apply(sessions).getValue());
    }

    @Test
    void shouldReturnDoveWhenTypesAreEqual() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T10:00"),
                session("2025-10-02T21:00", "2025-10-03T06:00")
        );

        assertEquals(Chronotype.DOVE, function.apply(sessions).getValue());
    }

    @Test
    void shouldIgnoreDaySessions() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T21:00", "2025-10-02T06:00"),
                session("2025-10-02T13:00", "2025-10-02T14:00"),
                session("2025-10-02T16:00", "2025-10-02T17:00")
        );

        assertEquals(Chronotype.LARK, function.apply(sessions).getValue());
    }

    @Test
    void shouldCountInterruptedNightOnce() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T03:00"),
                session("2025-10-02T04:00", "2025-10-02T10:00")
        );

        assertEquals(Chronotype.OWL, function.apply(sessions).getValue());
    }

    @Test
    void shouldReturnDoveWhenNoSessions() {
        assertEquals(Chronotype.DOVE, function.apply(List.of()).getValue());
    }
}
