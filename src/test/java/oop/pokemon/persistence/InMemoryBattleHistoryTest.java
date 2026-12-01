package oop.pokemon.persistence;

import org.junit.jupiter.api.Test; 
import java.util.List; 

import static org.junit.jupiter.api.Assertions.*;

class InMemoryBattleHistoryTest {
    private final BattleHistoryRepository repository = new InMemoryBattleHistoryRepository();

    @Test 
    void testSaveAndFind() {
        BattleRecord record = new BattleRecord("Ash", "Gary", "Ash", 5, "Easy", 0L);
        repository.save(record);
        assertEquals(List.of(record), repository.findAll());
    }

    @Test 
    void testWinsForCountsRightTrainer() {
        repository.save(new BattleRecord("Ash", "Gary", "Ash", 5, "Easy", 0L));
        repository.save(new BattleRecord("Ash", "Gary", "Gary", 6, "Easy", 1L));
        repository.save(new BattleRecord("Ash", "Cynthia", "Ash", 4, "Hard", 2L));
        assertEquals(2, repository.winsFor("Ash"));
        assertEquals(1, repository.winsFor("Gary"));
        assertEquals(0, repository.winsFor("Johnny"));
    }

    @Test 
    void testRejectBlankFields() {
        assertThrows(IllegalArgumentException.class, () -> new BattleRecord("", "Gary", "Ash", 5, "Easy", 0L));
        assertThrows(IllegalArgumentException.class, () -> new BattleRecord("Ash", "Gary", "Ash", -1, "Easy", 0L));
    }
}
