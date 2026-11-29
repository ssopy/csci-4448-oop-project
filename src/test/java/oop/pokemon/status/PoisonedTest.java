package oop.pokemon.status;

import oop.pokemon.model.Pokemon;
import org.junit.jupiter.api.Test; 

import static org.junit.jupiter.api.Assertions.*;

class PoisonedTest {
    private final Pokemon pokemon = StatusFixtures.pokemon("Test", 50);
    private final Poisoned poisoned = new Poisoned();

    @Test 
    void testDamagePerTurn(){
        poisoned.onTurnEnd(pokemon);
        assertEquals(88, pokemon.getCurrentHp());
    }

    @Test 
    void testPoisonCanFaint(){
        pokemon.takeDamage(95);
        poisoned.onTurnEnd(pokemon);
        assertTrue(pokemon.isFainted());
    }

    @Test 
    void testStatsUnchanged() {
        assertEquals(50, poisoned.modifyAttack(50));
        assertEquals(60, poisoned.modifySpeed(60));
    }
}
