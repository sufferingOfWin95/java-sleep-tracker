package ru.yandex.practicum.sleeptracker.functions;

import ru.yandex.practicum.sleeptracker.Chronotype;
import ru.yandex.practicum.sleeptracker.SleepAnalysisResult;
import ru.yandex.practicum.sleeptracker.SleepingSession;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ChronotypeFunction implements Function<List<SleepingSession>, SleepAnalysisResult> {
    private static final int OWL_SLEEP_HOUR = 23;
    private static final int OWL_WAKE_HOUR = 9;
    private static final int LARK_SLEEP_HOUR = 22;
    private static final int LARK_WAKE_HOUR = 7;

    @Override
    public SleepAnalysisResult apply(List<SleepingSession> sessions) {
        Map<LocalDate, List<SleepingSession>> sessionsByNight = sessions.stream()
                .filter(session -> !session.getNights().isEmpty())
                .collect(Collectors.groupingBy(session -> session.getNights().get(0)));

        Map<Chronotype, Long> nightsByType = sessionsByNight.entrySet().stream()
                .map(entry -> classifyNight(entry.getKey(), entry.getValue()))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        return new SleepAnalysisResult("Хронотип", findMostFrequent(nightsByType));
    }

    // Если за ночь было несколько сессий, берём первое засыпание и последнее пробуждение
    private Chronotype classifyNight(LocalDate night, List<SleepingSession> sessions) {
        LocalDateTime start = Collections.min(mapSessions(sessions, SleepingSession::getStart));
        LocalDateTime end = Collections.max(mapSessions(sessions, SleepingSession::getEnd));
        LocalDate evening = night.minusDays(1);

        if (start.isAfter(evening.atTime(OWL_SLEEP_HOUR, 0)) && end.isAfter(night.atTime(OWL_WAKE_HOUR, 0))) {
            return Chronotype.OWL;
        }
        if (start.isBefore(evening.atTime(LARK_SLEEP_HOUR, 0)) && end.isBefore(night.atTime(LARK_WAKE_HOUR, 0))) {
            return Chronotype.LARK;
        }
        return Chronotype.DOVE;
    }

    private List<LocalDateTime> mapSessions(Collection<SleepingSession> sessions,
                                            Function<SleepingSession, LocalDateTime> getter) {
        return sessions.stream().map(getter).collect(Collectors.toList());
    }

    private Chronotype findMostFrequent(Map<Chronotype, Long> nightsByType) {
        long max = nightsByType.values().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0);
        List<Chronotype> leaders = nightsByType.entrySet().stream()
                .filter(entry -> entry.getValue() == max)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        return leaders.size() == 1 ? leaders.get(0) : Chronotype.DOVE;
    }
}
