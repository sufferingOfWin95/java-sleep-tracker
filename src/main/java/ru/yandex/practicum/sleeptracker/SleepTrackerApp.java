package ru.yandex.practicum.sleeptracker;

import ru.yandex.practicum.sleeptracker.functions.AverageDurationFunction;
import ru.yandex.practicum.sleeptracker.functions.BadQualityCountFunction;
import ru.yandex.practicum.sleeptracker.functions.ChronotypeFunction;
import ru.yandex.practicum.sleeptracker.functions.MaxDurationFunction;
import ru.yandex.practicum.sleeptracker.functions.MinDurationFunction;
import ru.yandex.practicum.sleeptracker.functions.SessionCountFunction;
import ru.yandex.practicum.sleeptracker.functions.SleeplessNightsFunction;

import java.io.IOException;
import java.util.List;
import java.util.function.Function;

public class SleepTrackerApp {
    private static final List<Function<List<SleepingSession>, SleepAnalysisResult>> FUNCTIONS = List.of(
            new SessionCountFunction(),
            new MinDurationFunction(),
            new MaxDurationFunction(),
            new AverageDurationFunction(),
            new BadQualityCountFunction(),
            new SleeplessNightsFunction(),
            new ChronotypeFunction()
    );

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Укажите путь к файлу с логом сна");
            return;
        }

        try {
            List<SleepingSession> sessions = new SleepLogLoader().load(args[0]);
            FUNCTIONS.stream()
                    .map(function -> function.apply(sessions))
                    .forEach(System.out::println);
        } catch (SleepLogFormatException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл: " + args[0]);
        }
    }
}
