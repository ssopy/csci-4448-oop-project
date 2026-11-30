package oop.pokemon.strategy;

import oop.pokemon.model.Move; 
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type; 
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test; 

import static oop.pokemon.testutil.PokemonTestFactory.*;
import static org.junit.jupiter.api.Assertions.*;


class HighestPowerMoveStrategyTest {
    private final PokemonTestFactory factory = new PokemonTestFactory();
    private final MoveStrategy strategy = new HighestPowerMoveStrategy();
    private final Pokemon opponent = factory.createPokemon("Opponent", Type.WATER, 100, 50, TACKLE);

    @Test 
    void testPicksHighestPower() {
        Move flamethrower = new Move("Flamethrower", Type.FIRE, 90);
        Pokemon myself = factory.createPokemon("Test", Type.FIRE, 100, 50, TACKLE, flamethrower);
        assertEquals(flamethrower, strategy.chooseMove(myself, opponent));
    }

    @Test 
    void testSingleMove() {
        Pokemon myself = factory.createPokemon("Myself", Type.NORMAL, 100, 50, TACKLE);
        assertEquals(TACKLE, strategy.chooseMove(myself, opponent));
    }

    @Test 
    void testFaintedThrows() {
        Pokemon myself = factory.createPokemon("myself", Type.NORMAL, 100, 50, TACKLE);
        myself.takeDamage(100);
        assertThrows(IllegalStateException.class, () -> strategy.chooseMove(myself, opponent));
    }
}
