package oop.pokemon.persistence;

import org.junit.jupiter.api.Test; 
import org.junit.jupiter.api.io.TempDir; 

import java.nio.file.Files;
import java.nio.file.Path; 
import java.util.List; 

import static org.junit.jupiter.api.Assertions.*;

class JsonFileBattleHistoryRepositoryTest {
    @TempDir 
    Path tempDir;

    private BattleRecord record(String winner, int turns){
        return new BattleRecord("Ash", "Gary", winner, turns, "Hard", 1_700_000_000_000L + turns);
    }

    @Test 
    void testSurvivesNewRepo() {
        Path file = tempDir.resolve("history.json");
        new JsonFileBattleHistoryRepository(file).save(record("Ash", 7));

        List<BattleRecord> reloaded = new JsonFileBattleHistoryRepository(file).findAll();

        assertEquals(List.of(record("Ash", 7)), reloaded);
    }

    @Test 
    void testMissingFileEmpty() {
        assertTrue(new JsonFileBattleHistoryRepository(tempDir.resolve("nope.json")).findAll().isEmpty());
    }

    @Test 
    void testSavesKeepOrder() {
        BattleHistoryRepository repository = new JsonFileBattleHistoryRepository(tempDir.resolve("h.json"));
        repository.save(record("Ash", 1));
        repository.save(record("Gary", 2));
        repository.save(record("Ash", 3));

        assertEquals(List.of(record("Ash", 1), record("Gary", 2), record("Ash", 3)), repository.findAll());
        assertEquals(2, repository.winsFor("Ash"));
    }

    @Test 
    void testCreatesMissingFolders() {
        Path file = tempDir.resolve("nested/dir/history.json");
        new JsonFileBattleHistoryRepository(file).save(record("Ash", 1));
        assertTrue(Files.exists(file));
    }

    @Test 
    void testCorruptFileThrows() throws Exception{
        Path file = tempDir.resolve("corrupt.json");
        Files.writeString(file, "{not json");
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> new JsonFileBattleHistoryRepository(file).findAll());
        assertTrue(error.getMessage().contains(file.toString()));
    }

    @Test 
    void testFindAllUnModifiable(){
        BattleHistoryRepository repository = new JsonFileBattleHistoryRepository(tempDir.resolve("h.json"));
        repository.save(record("Ash", 1));
        assertThrows(UnsupportedOperationException.class, () -> repository.findAll().clear());
    }
}
