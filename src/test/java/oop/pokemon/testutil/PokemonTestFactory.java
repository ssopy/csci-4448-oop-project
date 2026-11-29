package oop.pokemon.testutil;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.PokemonSpecies;
import oop.pokemon.model.Stats;
import oop.pokemon.model.Type;

import java.util.List;

// shared test helper
public class PokemonTestFactory {
    //made these moves public so packages can import
    public static final Move TACKLE = new Move("Tackle", Type.NORMAL, 40);
    public static final Move EMBER = new Move("Ember", Type.FIRE, 40);

    public Pokemon createPokemon(String name, Type type, int hp, int speed, Move... moves) {
        Stats stats = new Stats(hp, 50, 50, speed);
        PokemonSpecies species = new PokemonSpecies(name, type, stats, List.of(moves));
        return new Pokemon(species);
    }
}
