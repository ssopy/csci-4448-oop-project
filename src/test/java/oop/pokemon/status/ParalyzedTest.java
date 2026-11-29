package oop.pokemon.status;

import oop.pokemon.model.Pokemon; 
import oop.pokemon.observer.StatusEvent;
import oop.pokemon.testutil.FixedRandom;
import org.junit.jupiter.api.Test; 

import java.util.List; 

import static org.junit.jupiter.api.Assertions.*;

class ParalyzedTest {
    private final Pokemon pokemon = StatusFixtures.pokemon("Test", 50);

    //each test case has DI with FixedRandom
    @Test 
    void testLowRollLosesTurn(){
        List<StatusEvent> events = StatusFixtures.recordStatusEvents(pokemon);
        assertFalse(new Paralyzed(new FixedRandom(0.1)).tryToAct(pokemon));
        assertEquals("Test is fully paralyzed!", events.get(0).message());
    }

    @Test 
    void testCanAct(){
        assertTrue(new Paralyzed(new FixedRandom(0.3)).tryToAct(pokemon));
    }

    @Test 
    void testEdgeCase(){
        assertTrue(new Paralyzed(new FixedRandom(0.25)).tryToAct(pokemon));
    }

    @Test 
    void testSpeedHalved() {
        assertEquals(30, new Paralyzed(new FixedRandom(0.9)).modifySpeed(60));
    }
}
