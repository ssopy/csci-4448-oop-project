package oop.pokemon.strategy;

import oop.pokemon.model.Move; 
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.Type; 
import oop.pokemon.testutil.PokemonTestFactory;
import org.junit.jupiter.api.Test; 

import static org.junit.jupiter.api.Assertions.*;

class SuperEffectiveMoveStrategyTest {
    private final PokemonTestFactory factory = new PokemonTestFactory();
    private final Move tackle = new Move("Tackle", Type.NORMAL, 60);
    private final Move ember = new Move("Ember", Type.FIRE, 40);
    private final Pokemon myself = factory.createPokemon("Test", Type.FIRE, 100, 40, tackle,ember);
    private final MoveStrategy strategy = new SuperEffectiveMoveStrategy();

    @Test 
    void testPicksBestMultiplier(){
        Pokemon grass = factory.createPokemon("Grass", Type.GRASS, 100, 50, tackle);
        Pokemon water = factory.createPokemon("Water", Type.WATER, 100, 50, tackle);
        assertEquals(ember, strategy.chooseMove(myself, grass));
        assertEquals(tackle, strategy.chooseMove(myself, water));
    }

    @Test 
    void testTieGoesToHigherPower(){
        Pokemon normal = factory.createPokemon("Normal", Type.NORMAL, 100, 50, tackle);
        assertEquals(tackle, strategy.chooseMove(myself, normal)); //same multiplier but 60 > 40
    }

    @Test 
    void testFaintedThrows(){
        Pokemon opponent = factory.createPokemon("Test", Type.NORMAL, 100, 40, tackle);
        myself.takeDamage(100);
        assertThrows(IllegalStateException.class, () -> strategy.chooseMove(myself, opponent));
    }
}
