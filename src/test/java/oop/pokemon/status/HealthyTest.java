package oop.pokemon.status;

import oop.pokemon.model.Pokemon;
import org.junit.jupiter.api.Test; 

import static org.junit.jupiter.api.Assertions.*; 

class HealthyTest{
    private final Pokemon pokemon = StatusFixtures.pokemon("Test", 50);

    @Test 
    void testAlwaysActs(){
        assertTrue(Healthy.INSTANCE.tryToAct(pokemon));
        //tries again
        assertTrue(Healthy.INSTANCE.tryToAct(pokemon));
    }

    @Test   
    void testTurnEndLeavesStatsUnchanged() {
        Healthy.INSTANCE.onTurnEnd(pokemon);
        assertEquals(100, pokemon.getCurrentHp());
        assertEquals(50, Healthy.INSTANCE.modifyAttack(50));
        assertEquals(60, Healthy.INSTANCE.modifySpeed(60));
    }

    @Test
    void testApplyReturnsIncoming(){
        Burned burned = new Burned();
        assertSame(burned, Healthy.INSTANCE.apply(burned));
    }
}