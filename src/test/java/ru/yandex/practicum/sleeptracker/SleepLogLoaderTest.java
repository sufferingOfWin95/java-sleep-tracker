package ru.yandex.practicum.sleeptracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SleepLogLoaderTest {
    private final SleepLogLoader loader = new SleepLogLoader();

    @TempDir
    Path tempDir;

    @Test
    void shouldLoadSessionsFromFile() throws IOException {
        Path file = tempDir.resolve("log.txt");
        Files.writeString(file, "01.10.25 22:15;02.10.25 08:00;GOOD\n03.10.25 23:30;04.10.25 06:20;BAD \n");

        List<SleepingSession> sessions = loader.load(file.toString());

        assertEquals(2, sessions.size());
        assertEquals(LocalDateTime.of(2025, 10, 1, 22, 15), sessions.get(0).getStart());
        assertEquals(LocalDateTime.of(2025, 10, 2, 8, 0), sessions.get(0).getEnd());
        assertEquals(SleepQuality.BAD, sessions.get(1).getQuality());
    }

    @Test
    void shouldThrowWhenFileNotFound() {
        assertThrows(IOException.class, () -> loader.load(tempDir.resolve("missing.txt").toString()));
    }
}
