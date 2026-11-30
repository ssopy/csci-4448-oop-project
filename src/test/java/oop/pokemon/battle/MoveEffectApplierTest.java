package oop.pokemon.battle;

import oop.pokemon.model.Move; 
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type; 
import oop.pokemon.status.*;
import oop.pokemon.testutil.FixedRandom;
import org.junit.jupiter.api.Test; 

import static org.junit.jupiter.api.Assertions.*;

class MoveEffectApplierTest {
    private final Move alwaysBurns = new Move("Ember", Type.FIRE, 40, StatusEffect.BURN, 1.0);
    private final Move neverBurns = new Move("Ember", Type.FIRE, 40, StatusEffect.BURN, 0.0);

    private final MoveEffectApplier applier = new MoveEffectApplier(new FixedRandom(0.99));
    private final Pokemon target = StatusFixtures.pokemon("Target", 50);

    @Test 
    void testChanceAlwaysInflicts(){
        applier.apply(alwaysBurns, target);
        assertInstanceOf(Burned.class, target.getStatus());
    }

    @Test 
    void testNeverInflicts(){
        //DI for a fixed chance of 0 vs 99
        new MoveEffectApplier(new FixedRandom(0.0)).apply(neverBurns, target);
        assertSame(Healthy.INSTANCE, target.getStatus());
    }

    @Test 
    void testFaintedUntouched(){
        target.takeDamage(100);
        applier.apply(alwaysBurns, target);
        assertSame(Healthy.INSTANCE, target.getStatus());
    }

    @Test 
    void testAilmentStays(){
        target.inflict(new Poisoned());
        applier.apply(alwaysBurns, target);
        assertInstanceOf(Poisoned.class, target.getStatus());
    }
}
