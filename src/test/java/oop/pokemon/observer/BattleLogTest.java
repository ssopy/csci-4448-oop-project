package oop.pokemon.observer;

import oop.pokemon.model.Pokemon;
import oop.pokemon.status.*; 
import org.junit.jupiter.api.Test; 

import java.util.ArrayList; 
import java.util.List; 

import static org.junit.jupiter.api.Assertions.*;

class BattleLogTest {
    @Test 
    void testRecordsStatsInOrder(){
        Pokemon pokemon = StatusFixtures.pokemon("Test", 50);
        BattleLog log = new BattleLog();
        pokemon.addObserver(log);

        pokemon.inflict(new Burned());
        pokemon.getStatus().onTurnEnd(pokemon);

        assertEquals(List.of("Test was burned!",
            "Test is burning!",
            "Test: HP 100 -> 94/100"), log.getEntries());
    }

    @Test 
    void testLambdaObserversCompile(){
        Pokemon pokemon = StatusFixtures.pokemon("Test", 50);
        List<HealthChangedEvent> healthOnly = new ArrayList<>();
        PokemonObserver lambda = healthOnly::add; 
        pokemon.addObserver(lambda);

        pokemon.inflict(new Burned());
        pokemon.takeDamage(10);

        assertEquals(1, healthOnly.size());
    }
}
