package ru.yandex.practicum.sleeptracker.functions;

import ru.yandex.practicum.sleeptracker.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SleeplessNightsFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {
    private static final String DESCRIPTION = "Бессонных ночей";

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        if (sessions.isEmpty()) {
            return new SleepAnalysisResult(DESCRIPTION, 0L);
        }

        LocalDate firstNight = findFirstNight(sessions.get(0).getStart());
        LocalDate lastNight = findLastNight(sessions.get(sessions.size() - 1).getEnd());

        Set<LocalDate> nightsWithSleep = sessions.stream()
                .flatMap(session -> session.getNights().stream())
                .collect(Collectors.toSet());

        long result = firstNight.datesUntil(lastNight.plusDays(1))
                .filter(night -> !nightsWithSleep.contains(night))
                .count();
        return new SleepAnalysisResult(DESCRIPTION, result);
    }

    // Лёг до полудня — считаем и прошедшую ночь, после полудня — начинаем со следующей
    private LocalDate findFirstNight(LocalDateTime firstStart) {
        LocalDate date = firstStart.toLocalDate();
        return firstStart.toLocalTime().isBefore(LocalTime.NOON) ? date : date.plusDays(1);
    }

    // Проснулся ровно в полночь — новая ночь ещё не началась, последней считаем предыдущую
    private LocalDate findLastNight(LocalDateTime lastEnd) {
        LocalDate date = lastEnd.toLocalDate();
        return lastEnd.toLocalTime().equals(LocalTime.MIDNIGHT) ? date.minusDays(1) : date;
    }
}
