package oop.pokemon.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TypeTest {
    private static final Type[] ORIGINAL = {Type.NORMAL, Type.FIRE, Type.WATER, Type.GRASS};

    @Test
    void testOriginalTypeChart() {
        double[][] expected = {
                {1.0, 1.0, 1.0, 1.0},
                {1.0, 0.5, 0.5, 2.0},
                {1.0, 2.0, 0.5, 0.5},
                {1.0, 0.5, 2.0, 0.5}
        };
        for (int attacker = 0; attacker < ORIGINAL.length; attacker++) {
            for (int defender = 0; defender < ORIGINAL.length; defender++) {
                assertMatchup(ORIGINAL[attacker], ORIGINAL[defender], expected[attacker][defender]);
            }
        }
    }

    @Test
    void testExpandedTypeRoster() {
        assertArrayEquals(new Type[]{
                Type.NORMAL, Type.FIRE, Type.WATER, Type.GRASS,
                Type.ELECTRIC, Type.ICE, Type.GROUND, Type.FLYING, Type.ROCK, Type.PSYCHIC
        }, Type.values());
    }

    @Test
    void testNewSuperEffectiveMatchups() {
        assertMatchup(Type.WATER, Type.ROCK, 2.0);
        assertMatchup(Type.ELECTRIC, Type.WATER, 2.0);
        assertMatchup(Type.ICE, Type.FLYING, 2.0);
        assertMatchup(Type.GROUND, Type.ELECTRIC, 2.0);
        assertMatchup(Type.ROCK, Type.FIRE, 2.0);
        assertMatchup(Type.FLYING, Type.GRASS, 2.0);
    }

    @Test
    void testNewResistedAndSimplifiedImmuneMatchups() {
        assertMatchup(Type.GRASS, Type.FLYING, 0.5);
        assertMatchup(Type.ELECTRIC, Type.GROUND, 0.5);
        assertMatchup(Type.GROUND, Type.FLYING, 0.5);
    }

    @Test
    void testNeutralMatchupDefaultsToOne() {
        assertMatchup(Type.PSYCHIC, Type.NORMAL, 1.0);
        assertMatchup(Type.NORMAL, Type.PSYCHIC, 1.0);
        assertMatchup(Type.ICE, Type.ELECTRIC, 1.0);
    }

    @Test
    void testEveryMatchupUsesASupportedMultiplier() {
        for (Type attacker : Type.values()) {
            for (Type defender : Type.values()) {
                double multiplier = attacker.multiplierAgainst(defender);
                assertTrue(multiplier == 0.5 || multiplier == 1.0 || multiplier == 2.0,
                        attacker + " vs " + defender + " has unsupported multiplier " + multiplier);
            }
        }
    }

    private static void assertMatchup(Type attacker, Type defender, double expected) {
        assertEquals(expected, attacker.multiplierAgainst(defender), attacker + " vs " + defender);
    }
}
