package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SleepTrackerAppTest {
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @TempDir
    Path tempDir;

    @BeforeEach
    void redirectOutput() {
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    @Test
    void shouldPrintAnalysisResults() throws IOException {
        Path file = tempDir.resolve("log.txt");
        Files.writeString(file, "01.10.25 22:15;02.10.25 08:00;GOOD\n");

        SleepTrackerApp.main(new String[]{file.toString()});

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Всего сессий сна: 1"));
        assertTrue(text.contains("Хронотип: Голубь"));
    }

    @Test
    void shouldPrintErrorWhenLogIsBroken() throws IOException {
        Path file = tempDir.resolve("broken.txt");
        Files.writeString(file, "01.10.25 22:15;02.10.25 08:00\n");

        SleepTrackerApp.main(new String[]{file.toString()});

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Ошибка в строке 1"));
    }

    @Test
    void shouldAskForFileWhenNoArguments() {
        SleepTrackerApp.main(new String[0]);

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Укажите путь к файлу"));
    }
}
