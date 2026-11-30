package oop.pokemon.model;

import com.google.gson.Gson; //objects -> JSON -> objects: https://github.com/google/gson 
import oop.pokemon.status.StatusEffect; 
import org.junit.jupiter.api.Test; 

import static org.junit.jupiter.api.Assertions.*;

class MoveTest {
    @Test 
    void testThreeArgCtorHasNoEffect(){
        Move tackle = new Move("Tackle", Type.NORMAL, 40);
        assertEquals(StatusEffect.NONE, tackle.effect());
        assertEquals(0.0, tackle.effectChance());
    }

    @Test 
    void testNullEffectIsNone(){
        assertEquals(StatusEffect.NONE, new Move("Tackle", Type.NORMAL, 40, null, 0.0).effect());
    }

    @Test 
    void testChanceOutofRange(){
        assertThrows(IllegalArgumentException.class, () -> new Move("Ember", Type.FIRE, 40, StatusEffect.BURN, -0.1));
        assertThrows(IllegalArgumentException.class, () -> new Move("Test", Type.FIRE, 40, StatusEffect.BURN, 1.1));
        assertThrows(IllegalArgumentException.class, () -> new Move("Test", Type.FIRE, 40, StatusEffect.BURN, Double.NaN));
    }

    @Test 
    void testGsonReadsEffects() {
        String json = """
        {"name":"Ember","type":"FIRE","power":40,"effect":"BURN","effectChance":0.1}""";
        Move ember = new Gson().fromJson(json, Move.class);
        assertEquals(new Move("Ember", Type.FIRE, 40, StatusEffect.BURN, 0.1), ember);
    }

    @Test 
    void testGsonWithoutEffectParses(){
        Move tackle = new Gson().fromJson("{\"name\":\"Tackle\",\"type\":\"NORMAL\",\"power\":40}", Move.class);
        assertEquals(new Move("Tackle", Type.NORMAL, 40), tackle);
    }
}
