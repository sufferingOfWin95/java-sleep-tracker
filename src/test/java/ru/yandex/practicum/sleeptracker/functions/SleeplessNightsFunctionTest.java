package ru.yandex.practicum.sleeptracker.functions;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.yandex.practicum.sleeptracker.TestSessions.session;

class SleeplessNightsFunctionTest {
    private final SleeplessNightsFunction function = new SleeplessNightsFunction();

    @Test
    void shouldReturnZeroWhenSleptEveryNight() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:00", "2025-10-02T07:00"),
                session("2025-10-02T23:00", "2025-10-03T07:00")
        );

        assertEquals(0L, function.apply(sessions).getValue());
    }

    @Test
    void shouldCountNightWhenSleptOnlyInMorning() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:00", "2025-10-02T07:00"),
                session("2025-10-03T07:00", "2025-10-03T11:00")
        );

        assertEquals(1L, function.apply(sessions).getValue());
    }

    @Test
    void shouldNotCountNightWhenFellAsleepAfterMidnight() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:00", "2025-10-02T03:00"),
                session("2025-10-03T02:00", "2025-10-03T07:00")
        );

        assertEquals(0L, function.apply(sessions).getValue());
    }

    @Test
    void shouldCountPreviousNightWhenFirstSessionStartsBeforeNoon() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-02T08:00", "2025-10-02T11:00"),
                session("2025-10-02T23:00", "2025-10-03T07:00")
        );

        assertEquals(1L, function.apply(sessions).getValue());
    }

    @Test
    void shouldNotCountPreviousNightWhenFirstSessionStartsAfterNoon() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-02T14:00", "2025-10-02T15:00"),
                session("2025-10-02T23:00", "2025-10-03T07:00")
        );

        assertEquals(0L, function.apply(sessions).getValue());
    }

    @Test
    void shouldCountNightsAcrossMonths() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-30T23:00", "2025-10-31T07:00"),
                session("2025-11-02T23:00", "2025-11-03T07:00")
        );

        assertEquals(2L, function.apply(sessions).getValue());
    }

    @Test
    void shouldNotCountNightsOutsideLog() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-02T14:00", "2025-10-02T15:00")
        );

        assertEquals(0L, function.apply(sessions).getValue());
    }

    @Test
    void shouldNotCountNightWhenLastSessionEndsAtMidnight() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T21:00", "2025-10-02T06:00"),
                session("2025-10-02T23:00", "2025-10-03T00:00")
        );

        assertEquals(0L, function.apply(sessions).getValue());
    }

    @Test
    void shouldReturnZeroWhenNoSessions() {
        assertEquals(0L, function.apply(List.of()).getValue());
    }
}
