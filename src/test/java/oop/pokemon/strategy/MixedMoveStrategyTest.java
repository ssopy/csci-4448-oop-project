package oop.pokemon.strategy;

import oop.pokemon.model.Move; 
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type;
import oop.pokemon.testutil.FixedRandom;
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test; 

import static oop.pokemon.testutil.PokemonTestFactory.*;
import static org.junit.jupiter.api.Assertions.*;


class MixedMoveStrategyTest {
    private final PokemonTestFactory factory = new PokemonTestFactory();
    private final Pokemon myself = factory.createPokemon("myself", Type.FIRE, 100, 50, TACKLE, EMBER);
    private final Pokemon opponent = factory.createPokemon("opponent", Type.NORMAL, 100, 50, TACKLE);
    private final MoveStrategy alwaysTackle = (s, o) -> TACKLE;
    private final MoveStrategy alwaysEmber = (s, o) -> EMBER;

    @Test 
    void testLowRollPrimary() {
        MoveStrategy mixed = new MixedMoveStrategy(alwaysEmber, alwaysTackle, 0.5, new FixedRandom(0.1));
        assertEquals(EMBER, mixed.chooseMove(myself, opponent));
    }

    @Test 
    void testChanceOutofRangeThrows() {
        assertThrows(IllegalArgumentException.class, () -> new MixedMoveStrategy(alwaysTackle, alwaysEmber, -0.1, new FixedRandom(0.5)));
        assertThrows(IllegalArgumentException.class, () -> new MixedMoveStrategy(alwaysTackle, alwaysEmber, 1.1, new FixedRandom(0.5)));
    }

    @Test 
    void testFaintedThrows() {
        MoveStrategy mixed = new MixedMoveStrategy(alwaysEmber, alwaysTackle, 0.5, new FixedRandom(0.1));
        myself.takeDamage(100);
        assertThrows(IllegalStateException.class, () -> mixed.chooseMove(myself, opponent));
    }
}
