package oop.pokemon.status;

import oop.pokemon.model.Pokemon;
import oop.pokemon.testutil.FixedRandom;
import org.junit.jupiter.api.Test; 

import static org.junit.jupiter.api.Assertions.*;

class BurnedTest {
    private final Pokemon pokemon = StatusFixtures.pokemon("Test", 50);
    private final Burned burned = new Burned();

    @Test 
    void testDamagePerTurn() {
        burned.onTurnEnd(pokemon);
        assertEquals(94, pokemon.getCurrentHp());
    }

    @Test 
    void testAttackHalved() {
        assertEquals(25, burned.modifyAttack(50));
        assertEquals(60, burned.modifySpeed(60));
        assertTrue(burned.tryToAct(pokemon));
    }

    @Test 
    void testDoesNotStack() {
        assertSame(burned, burned.apply(new Paralyzed(new FixedRandom(0.5))));
    }
}
