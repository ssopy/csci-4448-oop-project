package oop.pokemon.team;

import oop.pokemon.factory.PokemonFactory;
import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;
import oop.pokemon.model.PokemonSpecies;
import oop.pokemon.model.Stats;
import oop.pokemon.model.Type;

import java.util.List;

final class StubPokemonFactory implements PokemonFactory {
    private final List<String> roster;

    StubPokemonFactory() {
        this(List.of("Abra", "Bulbasaur", "Charmander", "Eevee",
                "Geodude", "Pidgey", "Pikachu", "Squirtle"));
    }

    StubPokemonFactory(List<String> roster) {
        this.roster = roster.stream().sorted().toList();
    }

    @Override
    public Pokemon createPokemon(String speciesName) {
        if (!roster.contains(speciesName)) {
            throw new IllegalArgumentException("Unknown Pokemon: " + speciesName);
        }
        return new Pokemon(new PokemonSpecies(speciesName, Type.NORMAL,
                new Stats(100, 50, 50, 50), List.of(new Move("Tackle", Type.NORMAL, 40))));
    }

    @Override
    public List<String> availableSpecies() {
        return roster;
    }
}
