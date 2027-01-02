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
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void shouldReportLineNumberWhenFieldIsMissing() throws IOException {
        assertFormatError("01.10.25 22:15;02.10.25 08:00;GOOD\n02.10.25 23:00;03.10.25 08:00\n", "строке 2");
    }

    @Test
    void shouldReportLineNumberWhenDateIsInvalid() throws IOException {
        assertFormatError("вчера;02.10.25 08:00;GOOD\n", "строке 1");
    }

    @Test
    void shouldReportLineNumberWhenQualityIsUnknown() throws IOException {
        assertFormatError("01.10.25 22:15;02.10.25 08:00;SUPER\n", "строке 1");
    }

    private void assertFormatError(String content, String expectedText) throws IOException {
        Path file = tempDir.resolve("broken.txt");
        Files.writeString(file, content);

        SleepLogFormatException exception = assertThrows(
                SleepLogFormatException.class,
                () -> loader.load(file.toString())
        );
        assertTrue(exception.getMessage().contains(expectedText));
    }
}
