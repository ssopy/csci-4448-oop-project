package oop.pokemon.strategy;

import org.junit.jupiter.api.Test; 
import java.util.Random; 

import static org.junit.jupiter.api.Assertions.*; 

class DifficultyTest {
    private final Random random = new Random(1);

    @Test 
    void testEachLevelBuildsStrategy() {
        assertInstanceOf(RandomMoveStrategy.class, Difficulty.EASY.create(random));
        assertInstanceOf(MixedMoveStrategy.class, Difficulty.MEDIUM.create(random));
        assertInstanceOf(SuperEffectiveMoveStrategy.class, Difficulty.HARD.create(random));
    }

    @Test 
    void testEveryLevelHasDisplayName() {
        for(Difficulty difficulty: Difficulty.values()){
            assertFalse(difficulty.displayName().isBlank(), difficulty.name());
        }
    }
}
