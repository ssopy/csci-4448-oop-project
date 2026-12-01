package oop.pokemon.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonFileBattleHistoryRepositoryTest {
    @TempDir
    Path folder;

    @Test
    void testMissingFileHasNoHistory() {
        JsonFileBattleHistoryRepository repository = repository();

        assertTrue(repository.findAll().isEmpty());
        assertEquals(0, repository.winsFor("Red"));
        assertFalse(Files.exists(repository.file()));
    }

    @Test
    void testSavedRecordSurvivesReopeningRepository() {
        Path file = folder.resolve("nested/history.json");
        BattleRecord record = record("Red", 12, "HARD", 123456789L);

        new JsonFileBattleHistoryRepository(file).save(record);

        assertEquals(List.of(record), new JsonFileBattleHistoryRepository(file).findAll());
    }

    @Test
    void testAppendsPreservePreviousRecordsAndWinCounts() {
        JsonFileBattleHistoryRepository repository = repository();
        BattleRecord win = record("Red", 12, "HARD", 100L);
        BattleRecord loss = record("CPU", 15, "MEDIUM", 200L);
        BattleRecord draw = record("DRAW", 20, "EASY", 300L);
        BattleRecord secondWin = record("Red", 10, "EASY", 400L);

        repository.save(win);
        repository.save(loss);
        repository.save(draw);
        new JsonFileBattleHistoryRepository(repository.file()).save(secondWin);

        assertEquals(List.of(win, loss, draw, secondWin), repository.findAll());
        assertEquals(2, repository.winsFor("Red"));
        assertEquals(1, repository.winsFor("CPU"));
        assertEquals(0, repository.winsFor("Blue"));
    }

    @Test
    void testSuccessfulSaveLeavesNoTemporaryFiles() throws IOException {
        JsonFileBattleHistoryRepository repository = repository();

        repository.save(record("Red", 12, "EASY", 100L));

        try (var files = Files.list(folder)) {
            assertEquals(List.of(repository.file()), files.toList());
        }
    }

    @Test
    void testCorruptHistoryIsReportedAndNotOverwritten() throws IOException {
        JsonFileBattleHistoryRepository repository = repository();
        String corrupt = "[{broken history";
        Files.writeString(repository.file(), corrupt);

        assertThrows(IllegalStateException.class, repository::findAll);
        assertThrows(IllegalStateException.class,
                () -> repository.save(record("Red", 12, "EASY", 100L)));

        assertEquals(corrupt, Files.readString(repository.file()));
        try (var files = Files.list(folder)) {
            assertEquals(List.of(repository.file()), files.toList());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "[{}]",
            "[null]",
            """
            [{"playerTrainer":"Red","cpuTrainer":"CPU","winner":"Red","turns":-1,"difficulty":"EASY","epochMillis":100}]
            """,
            """
            [{"playerTrainer":" ","cpuTrainer":"CPU","winner":"Red","turns":1,"difficulty":"EASY","epochMillis":100}]
            """,
            """
            [{"playerTrainer":"Red","cpuTrainer":" ","winner":"Red","turns":1,"difficulty":"EASY","epochMillis":100}]
            """,
            """
            [{"playerTrainer":"Red","cpuTrainer":"CPU","winner":" ","turns":1,"difficulty":"EASY","epochMillis":100}]
            """,
            """
            [{"playerTrainer":"Red","cpuTrainer":"CPU","winner":"Red","turns":1,"difficulty":" ","epochMillis":100}]
            """
    })
    void testInvalidRecordsAreReportedAndNotOverwritten(String invalidHistory) throws IOException {
        JsonFileBattleHistoryRepository repository = repository();
        Files.writeString(repository.file(), invalidHistory);

        assertThrows(IllegalStateException.class, repository::findAll);
        assertThrows(IllegalStateException.class,
                () -> repository.save(record("Red", 12, "EASY", 100L)));

        assertEquals(invalidHistory, Files.readString(repository.file()));
        try (var files = Files.list(folder)) {
            assertEquals(List.of(repository.file()), files.toList());
        }
    }

    @Test
    void testFailedMovePreservesTargetAndRemovesTemporaryFile() throws IOException {
        Path target = folder.resolve("history.json");
        Files.createDirectory(target);
        Path existing = Files.writeString(target.resolve("keep.txt"), "existing history");
        JsonFileBattleHistoryRepository repository = new JsonFileBattleHistoryRepository(target) {
            @Override
            public List<BattleRecord> findAll() {
                return List.of();
            }
        };

        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> repository.save(record("Red", 12, "EASY", 100L)));

        assertInstanceOf(IOException.class, failure.getCause());
        assertEquals("existing history", Files.readString(existing));
        try (var files = Files.list(folder)) {
            assertEquals(List.of(target), files.toList());
        }
    }

    private JsonFileBattleHistoryRepository repository() {
        return new JsonFileBattleHistoryRepository(folder.resolve("history.json"));
    }

    private BattleRecord record(String winner, int turns, String difficulty, long epochMillis) {
        return new BattleRecord("Red", "CPU", winner, turns, difficulty, epochMillis);
    }
}
