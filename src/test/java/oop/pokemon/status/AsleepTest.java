package oop.pokemon.status;

import oop.pokemon.model.Pokemon; 
import oop.pokemon.observer.StatusEvent;
import org.junit.jupiter.api.Test; 

import java.util.List; 

import static org.junit.jupiter.api.Assertions.*;

class AsleepTest {
    private final Pokemon pokemon = StatusFixtures.pokemon("Test", 50);

    @Test 
    void testWakeUp(){
        pokemon.inflict(new Asleep(2));

        List<StatusEvent> events = StatusFixtures.recordStatusEvents(pokemon);

        assertFalse(pokemon.getStatus().tryToAct(pokemon));
        assertFalse(pokemon.getStatus().tryToAct(pokemon));
        assertTrue(pokemon.getStatus().tryToAct(pokemon));

        assertSame(Healthy.INSTANCE, pokemon.getStatus());
        assertEquals("Test woke up!", events.get(events.size() -1).message());
    }

    @Test 
    void testRejectsTurnCountOfZero(){
        assertThrows(IllegalArgumentException.class, () -> new Asleep(0));
    }
}
