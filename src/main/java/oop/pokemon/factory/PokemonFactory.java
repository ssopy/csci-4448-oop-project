package oop.pokemon.factory;

import oop.pokemon.model.Pokemon;

import java.util.List;

/** Factory pattern: creates independent Pokemon instances from a roster. */
public interface PokemonFactory {
    Pokemon createPokemon(String speciesName);

    List<String> availableSpecies();
}
