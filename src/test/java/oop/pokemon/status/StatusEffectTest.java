package oop.pokemon.status;

import oop.pokemon.testutil.FixedRandom;
import org.junit.jupiter.api.Test; 

import java.util.Random; 

import static org.junit.jupiter.api.Assertions.*;

class StatusEffectTest {
    private final Random random = new FixedRandom(0.5);

    @Test 
    void testEachConstantCreatesState(){
        assertSame(Healthy.INSTANCE, StatusEffect.NONE.create(random));
        assertInstanceOf(Burned.class, StatusEffect.BURN.create(random));
        assertInstanceOf(Paralyzed.class, StatusEffect.PARALYSIS.create(random));
        assertInstanceOf(Asleep.class, StatusEffect.SLEEP.create(random));
        assertInstanceOf(Poisoned.class, StatusEffect.POISON.create(random));
    }

    @Test 
    void testSleepLastsOneToThreeTurns(){
        assertEquals(1, ((Asleep) StatusEffect.SLEEP.create(stubNextInt(0))).turnsLeft());
        assertEquals(3, ((Asleep) StatusEffect.SLEEP.create(stubNextInt(2))).turnsLeft());
    }

    @Test 
    void testEachCallNewInstance(){
        assertNotSame(StatusEffect.SLEEP.create(random), StatusEffect.SLEEP.create(random));
    }

    //helper for turn counting bounds
    private static Random stubNextInt(int value){
        return new Random(0){
            @Override 
            public int nextInt(int bound){
                assertEquals(3, bound);
                return value;
            }
        };
    }
}
